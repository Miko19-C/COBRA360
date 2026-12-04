package pe.edu.utp.cobra360.application.shared.eventos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.utp.cobra360.application.shared.audit.AuditoriaService;
@Service @RequiredArgsConstructor
public class ObservadorAuditoria implements ObservadorCobranza {
    private final AuditoriaService auditoria;
    public void actualizar(EventoCobranza evento) { auditoria.registrar(evento.tipo(),evento.mensaje()); }
}
