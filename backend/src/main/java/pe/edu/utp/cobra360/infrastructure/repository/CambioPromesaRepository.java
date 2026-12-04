package pe.edu.utp.cobra360.infrastructure.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import pe.edu.utp.cobra360.domain.model.CambioPromesa;
import pe.edu.utp.cobra360.domain.ports.CambioPromesaPort;
public interface CambioPromesaRepository extends JpaRepository<CambioPromesa,Long>, CambioPromesaPort {
    @Query(value="select * from cambio_promesa where id_promesa=:id and deshecho=false order by id desc limit 1 for update",nativeQuery=true)
    Optional<CambioPromesa> ultimo(@Param("id") Long id);
}
