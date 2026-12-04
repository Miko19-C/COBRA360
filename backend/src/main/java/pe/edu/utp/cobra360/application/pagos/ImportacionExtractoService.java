package pe.edu.utp.cobra360.application.pagos;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.cobra360.domain.ports.ExtractoBancarioPort;
import pe.edu.utp.cobra360.domain.AccesoDenegadoException;
import pe.edu.utp.cobra360.application.shared.security.AccesoService;
import pe.edu.utp.cobra360.application.command.Requests.RegistrarPago;
@Service @RequiredArgsConstructor
public class ImportacionExtractoService {
    private final ExtractoBancarioPort extractos;
    private final RegistroPagoService pagos;
    private final AccesoService acceso;
    @Transactional
    public Map<String,Object> importar(String contenido) {
        if(!acceso.supervisor()) throw new AccesoDenegadoException("Solo supervisión puede importar extractos.");
        var abonos=extractos.leer(contenido);
        // Orden estable: evita bloqueos cruzados entre dos importaciones concurrentes.
        for(var abono:abonos.stream().sorted(java.util.Comparator.comparing(ExtractoBancarioPort.Abono::deuda)
                .thenComparing(a->a.promesa()==null?0L:a.promesa())).toList()) {
            pagos.registrarPago(new RegistrarPago(abono.deuda(),abono.promesa(),abono.monto(),abono.fecha()),abono.referencia());
        }
        return Map.of("message",abonos.size()+" abonos importados. El extracto completo se confirmó en una transacción.","importados",abonos.size());
    }
}
