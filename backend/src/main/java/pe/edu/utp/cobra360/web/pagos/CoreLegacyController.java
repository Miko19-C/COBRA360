package pe.edu.utp.cobra360.web.pagos;
import org.springframework.web.bind.annotation.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import pe.edu.utp.cobra360.application.command.Requests.RegistrarPago;
import pe.edu.utp.cobra360.application.pagos.ConciliacionPagoService;
/** Compatibilidad explícita con PC2. Desactivada por defecto en la entrega final. */
@RestController @RequiredArgsConstructor
@ConditionalOnProperty(name="cobra360.legacy-simulation",havingValue="true")
public class CoreLegacyController {
    private final ConciliacionPagoService conciliacion;
    @PostMapping("/api/core/simular") public Object simular(@Valid @RequestBody RegistrarPago req) { return conciliacion.simular(req); }
}
