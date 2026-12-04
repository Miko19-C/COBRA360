package pe.edu.utp.cobra360.application.shared.eventos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.utp.cobra360.domain.ports.BandejaEventoPort;
@Service @RequiredArgsConstructor
public class ObservadorBandeja implements ObservadorCobranza {
    private final BandejaEventoPort bandeja;
    public void actualizar(EventoCobranza evento) { bandeja.guardar(evento.usuario(),evento.tipo(),evento.mensaje()); }
}
