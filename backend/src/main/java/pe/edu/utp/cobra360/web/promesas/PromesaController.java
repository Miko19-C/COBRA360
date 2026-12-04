package pe.edu.utp.cobra360.web.promesas;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import pe.edu.utp.cobra360.application.cartera.CarteraQueryService;
import pe.edu.utp.cobra360.application.promesas.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@RestController @RequestMapping("/api/promesas") @RequiredArgsConstructor
public class PromesaController {
    private final CarteraQueryService consultas;
    private final EdicionPromesaService edicion;
    @GetMapping public Object listar(){return consultas.promesas();}
    public record Reprogramacion(@PositiveOrZero long version,
        @NotNull @DecimalMin("0.01") @Digits(integer=10,fraction=2) BigDecimal monto,
        @NotNull LocalDate fecha, @NotBlank @Size(max=300) String motivo) { }
    public record Restauracion(@PositiveOrZero long version) { }
    @PostMapping("/{id}/reprogramar") public Object reprogramar(@PathVariable Long id,@Valid @RequestBody Reprogramacion req) {
        return edicion.ejecutar(new ComandoPromesa.Reprogramar(id,req.version(),req.monto(),req.fecha(),req.motivo()));
    }
    @PostMapping("/{id}/deshacer") public Object deshacer(@PathVariable Long id,@Valid @RequestBody Restauracion req) {
        return edicion.ejecutar(new ComandoPromesa.Deshacer(id,req.version()));
    }
}
