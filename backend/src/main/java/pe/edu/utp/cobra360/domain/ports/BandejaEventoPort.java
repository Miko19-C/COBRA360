package pe.edu.utp.cobra360.domain.ports;
import java.util.*;
public interface BandejaEventoPort {
    void guardar(String usuario,String tipo,String mensaje);
    List<Map<String,Object>> listar(String usuario);
}
