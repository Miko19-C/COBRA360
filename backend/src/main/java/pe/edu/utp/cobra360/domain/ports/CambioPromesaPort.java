package pe.edu.utp.cobra360.domain.ports;
import java.util.Optional;
import pe.edu.utp.cobra360.domain.model.CambioPromesa;
public interface CambioPromesaPort {
    <S extends CambioPromesa> S save(S cambio);
    Optional<CambioPromesa> ultimo(Long promesa);
}
