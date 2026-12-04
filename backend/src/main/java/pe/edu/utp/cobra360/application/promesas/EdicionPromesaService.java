package pe.edu.utp.cobra360.application.promesas;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.cobra360.domain.*;
import pe.edu.utp.cobra360.domain.model.*;
import pe.edu.utp.cobra360.domain.ports.*;
import pe.edu.utp.cobra360.domain.patterns.FamiliaCobranza;
import pe.edu.utp.cobra360.application.shared.security.AccesoService;
import pe.edu.utp.cobra360.application.shared.eventos.*;

@Service @RequiredArgsConstructor
public class EdicionPromesaService {
    private final IPromesaPagoRepository promesas;
    private final IDeudaRepository deudas;
    private final IPagoRepository pagos;
    private final CambioPromesaPort cambios;
    private final ConsultaSeguimientoPort consultas;
    private final AccesoService acceso;
    private final EventosCobranza eventos;
    private final Clock clock;

    @Transactional
    public Map<String,Object> ejecutar(ComandoPromesa comando) { return comando.ejecutar(this); }

    private PromesaPago obtener(Long id,long version) {
        Long deudaId=consultas.deudaDePromesa(id);
        // Mismo orden de bloqueo que pagos: deuda, promesa, recuerdo.
        var deuda=deudas.lockById(deudaId).orElseThrow();
        if(!acceso.supervisor() && !consultas.deudaAsignada(deudaId,acceso.asesorId(),LocalDate.now(clock)))
            throw new AccesoDenegadoException("Esta deuda está fuera de tu cartera vigente.");
        var promesa=promesas.lockById(id).orElseThrow();
        if(promesa.getVersion()!=version) throw new BusinessException("La promesa cambió. Actualiza los datos antes de continuar.");
        if(deuda.getSaldoActual().signum()<=0) throw new BusinessException("La deuda no tiene saldo pendiente.");
        if(promesa.getFechaCompromiso().isBefore(LocalDate.now(clock))) throw new BusinessException("La promesa vencida requiere una nueva gestión.");
        promesa.comportamiento().validarEdicion();
        if(!pagos.findByIdPromesa(id).isEmpty()) throw new BusinessException("No se puede modificar una promesa con pagos.");
        return promesa;
    }
    Map<String,Object> reprogramar(ComandoPromesa.Reprogramar c) {
        var p=obtener(c.id(),c.version());
        var deuda=deudas.lockById(consultas.deudaDeGestion(p.getIdGestion())).orElseThrow();
        FamiliaCobranza.paraTramo(deuda.getTramoMora()).crearPolitica()
            .validar(c.monto(),deuda.getSaldoActual(),c.fecha(),LocalDate.now(clock));
        if(c.monto().compareTo(p.getMontoComprometido())==0 && c.fecha().equals(p.getFechaCompromiso()))
            throw new BusinessException("Modifica el importe o la fecha para guardar un cambio.");
        var cambio=new CambioPromesa();
        cambio.setIdPromesa(p.getId()); cambio.setRecuerdo(p.capturar());
        cambio.setUsuario(acceso.usuario()); cambio.setMotivo(c.motivo().trim());
        cambio.setCreado(LocalDateTime.now(clock)); cambio.setVersionEsperada(p.getVersion()+1);
        cambios.save(cambio);
        p.reprogramar(c.monto(),c.fecha());
        eventos.publicar(new EventoCobranza(acceso.usuario(),"PROMESA_REPROGRAMADA",
            "Promesa #"+p.getId()+": S/ "+c.monto()+" para "+c.fecha()+". Motivo: "+c.motivo().trim()));
        return Map.of("message","Promesa reprogramada. Puedes deshacer el último cambio antes de registrar pagos.");
    }
    Map<String,Object> deshacer(ComandoPromesa.Deshacer c) {
        var p=obtener(c.id(),c.version());
        var cambio=cambios.ultimo(p.getId()).orElseThrow(()->new BusinessException("No hay cambios para deshacer."));
        if(cambio.getVersionEsperada()!=p.getVersion()) throw new BusinessException("Hay operaciones posteriores. No se puede restaurar este recuerdo.");
        p.restaurar(cambio.getRecuerdo());
        if(p.getFechaCompromiso().isBefore(LocalDate.now(clock))) throw new BusinessException("El recuerdo original ya está vencido; registra una nueva gestión.");
        cambio.setDeshecho(true);
        eventos.publicar(new EventoCobranza(acceso.usuario(),"PROMESA_RESTAURADA","Memento: restaurada promesa #"+p.getId()+"; cambio #"+cambio.getId()));
        return Map.of("message","Última reprogramación deshecha. Se restauraron el importe y la fecha originales.");
    }
}
