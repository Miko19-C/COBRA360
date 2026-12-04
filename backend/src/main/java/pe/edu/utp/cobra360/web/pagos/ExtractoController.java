package pe.edu.utp.cobra360.web.pagos;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import pe.edu.utp.cobra360.application.pagos.ImportacionExtractoService;
@RestController @RequiredArgsConstructor
public class ExtractoController {
    private final ImportacionExtractoService importacion;
    public record Extracto(@NotBlank @Size(max=200000) String contenido) { }
    @PostMapping("/api/extractos/importar")
    public Object importar(@Valid @RequestBody Extracto req) { return importacion.importar(req.contenido()); }
}
