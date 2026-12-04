# COBRA360: implementación y sustentación final

## Alcance del producto

COBRA360 registra cartera, contactos, compromisos, abonos y seguimiento. Conserva datos reales en MySQL, roles, sesiones, CSRF, validaciones, reportes, auditoría y migraciones. Los datos de demostración son ficticios. Registrar un pago documenta un abono recibido: no inicia una transferencia ni conecta por sí solo con BBVA.

La PC2 se conserva como base. La actualización agrega comportamiento a una operación real: reprogramar una promesa pendiente sin pagos y restaurar su último cambio. Un pago cambia su estado y genera dos proyecciones persistidas: auditoría y notificación del usuario que lo realizó. El historial y el recuerdo sobreviven a reinicios.

### Requerimientos y comprobación

| Requerimiento | Implementación y recorrido |
|---|---|
| Acceso y alcance por asesor | Spring Security, AccesoService y consultas filtradas; probar cada uno de los cuatro perfiles |
| Cartera diaria | Asignación por perfil y fecha, sin duplicación; usar Asignar cartera cuando cambia el día |
| Gestión con promesa | CobranzaFacade y RegistroGestionService, una transacción |
| Pago y saldo | RegistroPagoService con BigDecimal y bloqueo deuda → promesa |
| Reprogramación | Comando Reprogramar, control de versión, estado y motivo |
| Restauración | Comando Deshacer, recuerdo opaco, última edición vigente y sin pagos |
| Avisos | Observer actualiza auditoría y bandeja dentro de la transacción |
| Importación de extracto | ExtractoCsvAdapter normaliza centavos y fecha, máximo 200 filas, importación atómica |
| Reportes | Builder y Composite conservados |
| Evolución de datos | Flyway V1–V4, sin modificar las tres migraciones previas |

## Arquitectura y patrones previos

Frontend HTML/CSS/JavaScript modular; API Java 17/Spring Boot; aplicación por casos de uso; dominio con entidades, patrones y puertos; infraestructura JPA, JDBC y adaptadores. Las reglas ArchUnit impiden que dominio dependa de Spring/aplicación y que aplicación/controladores accedan directamente a JDBC o repositorios Spring Data.

Singleton, Prototype, Factory Method, Abstract Factory, Builder, Facade, Decorator y Composite conservan su integración previa. Adapter ahora dispone de un flujo de archivo CSV que efectivamente registra abonos. La simulación de la PC2 se conserva solo como compatibilidad explícita mediante `cobra360.legacy-simulation=true`; no forma parte del flujo final predeterminado. No existe integración bancaria externa certificada. El Centro técnico enumera los 13 patrones; las tarjetas guían el recorrido y no sustituyen la demostración de escrituras reales.

## Patrones de comportamiento

### State

`PromesaPago` es el contexto. `EstadoPromesa` es el contrato; Pendiente, Parcial, Cumplida e Incumplida determinan si editar y pagar está permitido. El pago real invoca `aplicarAbono`, que delega la autorización en el estado y determina el nuevo estado por acumulado y fecha. Solo una promesa pendiente sin abonos puede reprogramarse. Una incumplida puede recibir pagos hasta cumplir el compromiso, pero requiere una nueva gestión para renegociar.

```mermaid
classDiagram
class PromesaPago {
  +comportamiento() EstadoPromesa
  +aplicarAbono(acumulado, hoy)
  +reprogramar(monto, fecha)
}
class EstadoPromesa {
  <<interface>>
  +validarEdicion()
  +validarPago()
}
EstadoPromesa <|.. Pendiente
EstadoPromesa <|.. Parcial
EstadoPromesa <|.. Cumplida
EstadoPromesa <|.. Incumplida
PromesaPago --> EstadoPromesa : delega
```

```mermaid
sequenceDiagram
actor Asesor
participant API as PagoController
participant Pago as RegistroPagoService
participant Promesa as PromesaPago
participant Estado as EstadoPromesa
Asesor->>API: confirmar abono
API->>Pago: registrarPago
Pago->>Pago: bloquear deuda y promesa, validar
Pago->>Promesa: aplicarAbono(acumulado, hoy)
Promesa->>Estado: validarPago()
Estado-->>Promesa: operación permitida
Promesa->>Promesa: actualizar estado por importe y fecha
Pago-->>Asesor: saldo y compromiso actualizados
```

### Observer

`EventosCobranza` es el sujeto y recibe una lista de `ObservadorCobranza`. `ObservadorAuditoria` y `ObservadorBandeja` son suscriptores concretos. El pago y la reprogramación publican eventos. Ambos observadores trabajan sincrónicamente dentro de la transacción original: si falla uno, no se confirma el negocio ni sus proyecciones. La bandeja se filtra por el usuario autenticado y se consulta desde la campana. No se afirma entrega de correo, SMS ni notificaciones push.

```mermaid
classDiagram
class EventosCobranza {
  +publicar(EventoCobranza)
}
class ObservadorCobranza {
  <<interface>>
  +actualizar(EventoCobranza)
}
EventosCobranza o-- "0..*" ObservadorCobranza
ObservadorCobranza <|.. ObservadorAuditoria
ObservadorCobranza <|.. ObservadorBandeja
ObservadorAuditoria --> AuditoriaService
ObservadorBandeja --> BandejaEventoPort
```

```mermaid
sequenceDiagram
participant Caso as Caso de uso transaccional
participant Sujeto as EventosCobranza
participant Audit as ObservadorAuditoria
participant Inbox as ObservadorBandeja
Caso->>Sujeto: publicar(evento)
Sujeto->>Audit: actualizar(evento)
Audit->>Audit: guardar auditoría
Sujeto->>Inbox: actualizar(evento)
Inbox->>Inbox: guardar notificación
Sujeto-->>Caso: proyecciones completadas
Caso->>Caso: confirmar transacción
```

### Command

`ComandoPromesa` es el contrato. Los records inmutables `Reprogramar` y `Deshacer` contienen la petición. `EdicionPromesaService.ejecutar` actúa como invocador transaccional y delega en el comando, que llama al receptor para realizar el caso de uso. El controlador valida el DTO y construye el comando. El motivo, autor y fecha se conservan en `cambio_promesa`; las solicitudes no se ejecutan como tareas arbitrarias ni se deshacen pagos.

```mermaid
classDiagram
class ComandoPromesa {
  <<interface>>
  +ejecutar(receptor)
}
ComandoPromesa <|.. Reprogramar
ComandoPromesa <|.. Deshacer
PromesaController --> ComandoPromesa : crea
EdicionPromesaService --> ComandoPromesa : invoca
Reprogramar --> EdicionPromesaService : receptor
Deshacer --> EdicionPromesaService : receptor
```

```mermaid
sequenceDiagram
actor Usuario
participant Web as PromesaController
participant Servicio as EdicionPromesaService
participant Comando as Reprogramar
Usuario->>Web: POST reprogramar
Web->>Web: validar entrada y crear comando
Web->>Servicio: ejecutar(comando)
Servicio->>Comando: ejecutar(receptor)
Comando->>Servicio: reprogramar(datos)
Servicio->>Servicio: validar acceso, versión, estado y saldo
Servicio-->>Usuario: resultado confirmado
```

### Memento

`PromesaPago` es el originador. Su clase anidada `Memento` tiene campos privados y no expone getters del estado guardado. `CambioPromesa` es el cuidador y conserva el recuerdo sin interpretarlo. JPA persiste el embebido usando acceso a campos. Solo el originador implementa `capturar` y `restaurar`.

La restauración exige que no existan pagos ni cambios posteriores, que la fecha original no esté vencida y que coincida la versión esperada. Se ofrece deshacer la última reprogramación vigente, no una pila ilimitada de versiones ni una reversión contable. Un segundo deshacer del mismo cambio se rechaza. `@Version` y el orden de bloqueo compartido con pagos evitan sobrescribir una modificación concurrente.

```mermaid
classDiagram
class PromesaPago {
  +capturar() Memento
  +restaurar(Memento)
}
class Memento {
  -monto
  -fecha
}
class CambioPromesa {
  -recuerdo Memento
  -versionEsperada
  -deshecho
}
PromesaPago +-- Memento
CambioPromesa *-- Memento : conserva sin interpretar
EdicionPromesaService --> CambioPromesa
EdicionPromesaService --> PromesaPago
```

```mermaid
sequenceDiagram
actor Usuario
participant Servicio as EdicionPromesaService
participant Originador as PromesaPago
participant Cuidador as CambioPromesa
Usuario->>Servicio: reprogramar
Servicio->>Originador: capturar()
Originador-->>Servicio: recuerdo opaco
Servicio->>Cuidador: persistir recuerdo y versión esperada
Servicio->>Originador: reprogramar(monto, fecha)
Usuario->>Servicio: deshacer(version)
Servicio->>Cuidador: obtener último cambio no deshecho
Servicio->>Servicio: validar ausencia de cambios y pagos posteriores
Servicio->>Originador: restaurar(recuerdo)
Servicio->>Cuidador: marcar deshecho
```

## Auditoría de antipatrones

Un antipatrón es una solución recurrente que produce consecuencias negativas y admite una alternativa de diseño. No equivale a un error de sintaxis. La comparación parte del código publicado de PC2, commit `7d36b26`, frente a la actualización final; puede verificarse con `git diff 7d36b26 -- <archivo>`.

| Riesgo de desarrollo | Evidencia anterior | Refactorización verificable | Efecto |
|---|---|---|---|
| Spaghetti Code en el ciclo de vida | `RegistroPagoService` decide cadenas de estado mediante ternario anidado dentro del registro contable | `PromesaPago.aplicarAbono` delega autorización polimórfica en `EstadoPromesa`; el caso de uso conserva bloqueo y persistencia | El mismo contexto protege pago, edición y restauración |
| Lava Flow de un proveedor de prueba | `PagoController` expone directamente `/core/simular`; el formulario final reutilizaba el core artificial | La ruta se aísla en `CoreLegacyController`, desactivada por defecto; `ExtractoCsvAdapter` y `ImportacionExtractoService` atienden un archivo real | Se preserva historia PC2 sin usar simulación como flujo final |

Ejemplo anterior de ciclo de vida:

```java
promesa.setEstado(acumulado.compareTo(promesa.getMontoComprometido())>=0?"CUMPLIDA":
    promesa.getFechaCompromiso().isBefore(LocalDate.now(clock))?"INCUMPLIDA":"PARCIAL");
```

Después, en el caso de uso:

```java
promesa.aplicarAbono(acumulado, LocalDate.now(clock));
```

En el contexto:

```java
comportamiento().validarPago();
estado = EstadoPromesa.evaluar(acumulado, montoComprometido, fechaCompromiso, hoy);
```

El cálculo de clasificación sigue siendo una decisión por valores; State concentra el comportamiento autorizado de cada estado y evita que cada caso de uso vuelva a implementar sus permisos.

Antes, el controlador estándar exponía:

```java
@PostMapping("/core/simular")
public Object simular(@Valid @RequestBody RegistrarPago req) {
    return conciliacion.simular(req);
}
```

Después, esa compatibilidad exige una opción explícita:

```java
@ConditionalOnProperty(name="cobra360.legacy-simulation", havingValue="true")
public class CoreLegacyController { /* compatibilidad PC2 */ }
```

El flujo final usa `POST /api/extractos/importar`, normaliza formatos y confirma los abonos en MySQL. No afirma validar un extracto directamente con una entidad bancaria.

### Riesgos organizacionales y medidas de mitigación

La sustentación está preparada con Mirko como único integrante confirmado. No se atribuyen reuniones, reparto de tareas ni incidentes a compañeros inexistentes. Los siguientes puntos se presentan como riesgos del proceso individual, observables en la evolución de los entregables, no como una historia inventada de gestión grupal.

| Riesgo | Indicio en el trabajo | Medida aplicada |
|---|---|---|
| Scope Creep | Se añadieron despliegue AWS, HTTPS y revisión estética durante el cierre de PC2 | Separar implementación funcional de operaciones; conservar guía y matriz, acotar a cuatro patrones finales y cuatro días de demo |
| Smoke and Mirrors | Una presentación y una interfaz pulidas pueden aparentar más cobertura que los flujos realmente implementados | Distinguir simulación de archivo real, desactivar simulador por defecto, probar escrituras y rollback, declarar pendientes documentales y no garantizar 100%/nota |

El estudiante debe validar estas conclusiones antes de incluirlas como diagnóstico personal en el informe oficial. Tener un riesgo no demuestra por sí solo que todo el antipatrón se materializó.

## Matriz de trazabilidad GRASP

| Patrón | Clase y responsabilidad real | Evidencia |
|---|---|---|
| Experto en Información | PromesaPago conoce importe, fecha y estado | aplicarAbono, capturar, restaurar |
| Creador | RegistroGestionService registra y construye la promesa asociada a la gestión | Se crea después de persistir la gestión y validar la familia |
| Controlador | PromesaController y EdicionPromesaService reciben y coordinan reprogramación/deshacer | DTO validado → comando → dominio |
| Alta Cohesión | ExtractoCsvAdapter convierte formatos; ImportacionExtractoService coordina lote; RegistroPagoService aplica abono | Responsabilidades sin mezclarse con HTTP |
| Bajo Acoplamiento | ExtractoBancarioPort, CambioPromesaPort, BandejaEventoPort | Casos de uso sin JdbcTemplate/JpaRepository |
| Polimorfismo | EstadoPromesa, ComandoPromesa y ObservadorCobranza | Selección de comportamiento mediante contratos |
| Fabricación Pura | ObservadorAuditoria, JdbcBandejaEventoAdapter y repositorios | Soporte técnico externo al concepto de deuda |

## Extracto CSV operativo

Supervisión abre Pagos → Importar extracto CSV. UTF-8, punto y coma, sin comillas ni separadores de miles, hasta 200 abonos y 200 KB. Formato:

```csv
referencia;id_deuda;id_promesa;monto_centavos;fecha
OPERACION-UNICA;13;;12550;20261204
```

El ejemplo describe el formato; antes de cargarlo hay que comprobar que deuda, saldo, fecha y referencia corresponden a la operación autorizada. `12550` significa S/125.50. Fecha AAAAMMDD. `id_promesa` vacío significa abono sin promesa. La referencia única se guarda con prefijo `CSV-`; repetirla se rechaza, sin un segundo descuento. Si una fila falla, se revierte todo el lote, incluidos auditoría y avisos. El archivo no inicia movimientos bancarios.

## Pruebas y despliegue

Ejecutar `./mvnw.cmd verify`, `npm --prefix frontend run check` y `npm --prefix frontend test`. Las pruebas de integración usan MySQL temporal aislado mediante Testcontainers. V4 añade control de versión, recuerdos y bandeja; nunca se edita una migración aplicada ni se elimina el volumen existente.

El despliegue AWS usa Docker Compose con MySQL privado, aplicación en localhost y Caddy con HTTPS. La instancia se reactiva conservando el volumen. Al no usar IP elástica, la IP y el dominio de demostración cambian al iniciar. La instancia se apaga el 8 de diciembre de 2026 a las 12:23:37 de Perú; apagar conserva el disco y no elimina su almacenamiento.

## Guion de sustentación final

La guía enumera ocho diapositivas: 1 carátula/repositorio; 2 resumen/arquitectura; 3 State/Observer; 4 Command/Memento; 5 antipatrones; 6 GRASP; 7–8 demo. Las indicaciones generales fijan 10 minutos de exposición y demo más 5 de preguntas, aunque el apartado de diapositivas menciona 15. Preparar 10 minutos de contenido y consultar al docente ante esa discrepancia.

Demo: crear una promesa para fecha futura; reprogramarla; abrir campana y auditoría; volver a abrir y deshacer; registrar abono parcial; verificar que desaparece Reprogramar y el servidor lo rechaza; completar la promesa; mostrar reportes y cuatro migraciones. Para Adapter, importar un extracto válido con referencia nueva e intentar repetirlo. No alterar pagos existentes para fabricar evidencias.

## Entregables que requieren actualización antes de la entrega oficial

El Word y Canva de PC2 no sustituyen el informe final. Se requieren Word y PDF finales con capturas de esta versión, UML de clases/secuencia, comparación de antipatrones y matriz GRASP; ocho diapositivas con la demo final; revisión personal del diagnóstico organizacional y datos de carátula/sección. La guía exige estructura de ramas main/develop/feature; se conserva la historia, no se reescriben commits ni se inventa una colaboración anterior.
