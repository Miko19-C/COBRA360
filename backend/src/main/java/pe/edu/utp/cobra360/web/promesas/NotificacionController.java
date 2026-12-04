package pe.edu.utp.cobra360.web.promesas;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.cobra360.domain.ports.BandejaEventoPort;
import pe.edu.utp.cobra360.application.shared.security.AccesoService;
@RestController @RequiredArgsConstructor
public class NotificacionController {
    private final BandejaEventoPort bandeja;
    private final AccesoService acceso;
    @GetMapping("/api/notificaciones") public Object listar() { return bandeja.listar(acceso.usuario()); }
}
