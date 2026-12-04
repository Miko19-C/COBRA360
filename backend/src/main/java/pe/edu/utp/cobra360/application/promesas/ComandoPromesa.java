package pe.edu.utp.cobra360.application.promesas;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
/** Command: petición inmutable, invocador y receptor con responsabilidades independientes. */
public interface ComandoPromesa {
    Map<String,Object> ejecutar(EdicionPromesaService receptor);
    record Reprogramar(Long id, long version, BigDecimal monto, LocalDate fecha, String motivo) implements ComandoPromesa {
        public Map<String,Object> ejecutar(EdicionPromesaService receptor) { return receptor.reprogramar(this); }
    }
    record Deshacer(Long id,long version) implements ComandoPromesa {
        public Map<String,Object> ejecutar(EdicionPromesaService receptor) { return receptor.deshacer(this); }
    }
}
