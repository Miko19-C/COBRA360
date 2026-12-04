package pe.edu.utp.cobra360.application.shared.eventos;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
/** Observer síncrono: las proyecciones se confirman o revierten con la operación. */
@Service @RequiredArgsConstructor
public class EventosCobranza {
    private final List<ObservadorCobranza> observadores;
    public void publicar(EventoCobranza evento) { observadores.forEach(o->o.actualizar(evento)); }
}
