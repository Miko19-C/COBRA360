package pe.edu.utp.cobra360.domain.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Entidad del modelo relacional aprobado en PC1. */
@Entity @Table(name="promesa_pago")
@Getter @Setter @NoArgsConstructor
public class PromesaPago {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id_promesa") private Long id;
    private Long idGestion;
    @Column(precision=12, scale=2) private BigDecimal montoComprometido;
    private LocalDate fechaCompromiso;
    private String estado;
    @Version private long version;

    public pe.edu.utp.cobra360.domain.patterns.EstadoPromesa comportamiento() {
        return pe.edu.utp.cobra360.domain.patterns.EstadoPromesa.de(estado);
    }
    public void aplicarAbono(BigDecimal acumulado, LocalDate hoy) {
        comportamiento().validarPago();
        estado=pe.edu.utp.cobra360.domain.patterns.EstadoPromesa.evaluar(acumulado,montoComprometido,fechaCompromiso,hoy);
    }
    public void reprogramar(BigDecimal monto, LocalDate fecha) {
        comportamiento().validarEdicion();
        montoComprometido=monto; fechaCompromiso=fecha;
    }
    public Memento capturar() { return new Memento(montoComprometido,fechaCompromiso); }
    public void restaurar(Memento recuerdo) {
        comportamiento().validarEdicion();
        montoComprometido=recuerdo.monto; fechaCompromiso=recuerdo.fecha;
    }
    /** Recuerdo opaco: solo el originador lee sus campos; el cuidador lo conserva. */
    @Embeddable
    public static class Memento {
        @Column(name="monto_anterior",precision=12,scale=2) private BigDecimal monto;
        @Column(name="fecha_anterior") private LocalDate fecha;
        protected Memento() { }
        private Memento(BigDecimal monto,LocalDate fecha) { this.monto=monto; this.fecha=fecha; }
    }
}
