package pe.edu.utp.cobra360.infrastructure.core;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.springframework.stereotype.Component;
import pe.edu.utp.cobra360.domain.BusinessException;
import pe.edu.utp.cobra360.domain.ports.ExtractoBancarioPort;

/** Adapter de un archivo real: normaliza unidades enteras y fecha básica al contrato de pagos. */
@Component
public class ExtractoCsvAdapter implements ExtractoBancarioPort {
    public List<Abono> leer(String contenido) {
        if(contenido==null || contenido.length()>200_000) throw new BusinessException("El extracto debe tener como máximo 200 KB de texto.");
        var lineas=contenido.replace("\uFEFF","").strip().lines().toList();
        if(lineas.size()<2 || lineas.size()>201) throw new BusinessException("Incluye entre 1 y 200 abonos en el extracto.");
        if(!lineas.get(0).equals("referencia;id_deuda;id_promesa;monto_centavos;fecha"))
            throw new BusinessException("Cabecera esperada: referencia;id_deuda;id_promesa;monto_centavos;fecha");
        var abonos=new ArrayList<Abono>(); var referencias=new HashSet<String>();
        for(int i=1;i<lineas.size();i++) {
            try {
                var campos=lineas.get(i).split(";",-1);
                if(campos.length!=5 || !campos[0].matches("[A-Za-z0-9_.-]{1,70}")) throw new IllegalArgumentException();
                if(!referencias.add(campos[0])) throw new IllegalArgumentException();
                long deuda=Long.parseLong(campos[1]);
                Long promesa=campos[2].isBlank()?null:Long.valueOf(campos[2]);
                if(deuda<=0 || (promesa!=null && promesa<=0) || !campos[3].matches("[0-9]{1,12}")) throw new IllegalArgumentException();
                var monto=new BigDecimal(campos[3]).movePointLeft(2);
                if(monto.signum()<=0) throw new IllegalArgumentException();
                abonos.add(new Abono("CSV-"+campos[0],deuda,promesa,monto,LocalDate.parse(campos[4],DateTimeFormatter.BASIC_ISO_DATE)));
            } catch(RuntimeException ex) { throw new BusinessException("Fila "+(i+1)+" inválida: revisa referencia única, identificadores, centavos y fecha AAAAMMDD."); }
        }
        return List.copyOf(abonos);
    }
}
