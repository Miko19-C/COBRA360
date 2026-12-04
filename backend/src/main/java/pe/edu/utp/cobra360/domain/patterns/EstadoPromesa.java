package pe.edu.utp.cobra360.domain.patterns;

import java.math.BigDecimal;
import java.time.LocalDate;
import pe.edu.utp.cobra360.domain.BusinessException;

/** State: cada estado decide qué operaciones admite, sin condicionales en el caso de uso. */
public interface EstadoPromesa {
    void validarEdicion();
    void validarPago();
    enum Pendiente implements EstadoPromesa {
        INSTANCE;
        public void validarEdicion() { }
        public void validarPago() { }
    }
    enum Parcial implements EstadoPromesa {
        INSTANCE;
        public void validarEdicion() { throw new BusinessException("Una promesa con pagos no puede reprogramarse."); }
        public void validarPago() { }
    }
    enum Cumplida implements EstadoPromesa {
        INSTANCE;
        public void validarEdicion() { throw new BusinessException("La promesa cumplida no admite cambios."); }
        public void validarPago() { throw new BusinessException("La promesa ya está cumplida."); }
    }
    enum Incumplida implements EstadoPromesa {
        INSTANCE;
        public void validarEdicion() { throw new BusinessException("Una promesa vencida requiere una nueva gestión."); }
        public void validarPago() { }
    }
    java.util.Map<String,EstadoPromesa> ESTADOS=java.util.Map.of(
        "PENDIENTE",Pendiente.INSTANCE,"PARCIAL",Parcial.INSTANCE,
        "CUMPLIDA",Cumplida.INSTANCE,"INCUMPLIDA",Incumplida.INSTANCE);
    static EstadoPromesa de(String nombre) {
        var estado=ESTADOS.get(nombre);
        if(estado==null) throw new BusinessException("Estado de promesa desconocido.");
        return estado;
    }
    static String evaluar(BigDecimal abonado, BigDecimal compromiso, LocalDate fecha, LocalDate hoy) {
        if(abonado.compareTo(compromiso)>=0) return "CUMPLIDA";
        if(fecha.isBefore(hoy)) return "INCUMPLIDA";
        return abonado.signum()>0 ? "PARCIAL" : "PENDIENTE";
    }
}
