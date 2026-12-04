package pe.edu.utp.cobra360.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/** Cuidador de Memento: no inspecciona ni modifica el recuerdo. */
@Entity @Table(name="cambio_promesa") @Getter @Setter @NoArgsConstructor
public class CambioPromesa {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private Long idPromesa;
    @Embedded private PromesaPago.Memento recuerdo;
    private long versionEsperada;
    private String usuario;
    private String motivo;
    private LocalDateTime creado;
    private boolean deshecho;
}
