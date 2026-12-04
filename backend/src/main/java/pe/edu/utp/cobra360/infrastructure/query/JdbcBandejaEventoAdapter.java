package pe.edu.utp.cobra360.infrastructure.query;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.jdbc.core.JdbcTemplate;
import pe.edu.utp.cobra360.domain.ports.BandejaEventoPort;
@Component @RequiredArgsConstructor
public class JdbcBandejaEventoAdapter implements BandejaEventoPort {
    private final JdbcTemplate jdbc;
    public void guardar(String usuario,String tipo,String mensaje) {
        jdbc.update("insert into notificacion_evento(usuario,tipo,mensaje,creado) values(?,?,?,CURRENT_TIMESTAMP(6))",usuario,tipo,mensaje);
    }
    public List<Map<String,Object>> listar(String usuario) {
        return jdbc.queryForList("select id,tipo,mensaje,creado from notificacion_evento where usuario=? order by id desc limit 30",usuario);
    }
}
