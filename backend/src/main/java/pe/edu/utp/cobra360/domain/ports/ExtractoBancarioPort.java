package pe.edu.utp.cobra360.domain.ports;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
public interface ExtractoBancarioPort {
    record Abono(String referencia,Long deuda,Long promesa,BigDecimal monto,LocalDate fecha) { }
    List<Abono> leer(String contenido);
}
