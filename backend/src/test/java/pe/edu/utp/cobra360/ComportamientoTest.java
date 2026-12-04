package pe.edu.utp.cobra360;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import pe.edu.utp.cobra360.domain.model.PromesaPago;
import pe.edu.utp.cobra360.domain.BusinessException;
import pe.edu.utp.cobra360.application.shared.eventos.*;
class ComportamientoTest {
    private PromesaPago promesa() {
        var p=new PromesaPago(); p.setEstado("PENDIENTE"); p.setMontoComprometido(new BigDecimal("100"));
        p.setFechaCompromiso(LocalDate.of(2026,12,8)); return p;
    }
    @Test void stateParcialImpideEdicionYCumplidaImpidePago() {
        var p=promesa(); p.aplicarAbono(new BigDecimal("40"),LocalDate.of(2026,12,4));
        assertThat(p.getEstado()).isEqualTo("PARCIAL");
        assertThatThrownBy(()->p.reprogramar(new BigDecimal("120"),LocalDate.of(2026,12,9))).isInstanceOf(BusinessException.class);
        p.aplicarAbono(new BigDecimal("100"),LocalDate.of(2026,12,4));
        assertThat(p.getEstado()).isEqualTo("CUMPLIDA");
        assertThatThrownBy(()->p.aplicarAbono(new BigDecimal("110"),LocalDate.of(2026,12,4))).isInstanceOf(BusinessException.class);
    }
    @Test void statePagoAtrasadoSigueIncumplidaHastaCompletar() {
        var p=promesa(); p.aplicarAbono(new BigDecimal("40"),LocalDate.of(2026,12,10));
        assertThat(p.getEstado()).isEqualTo("INCUMPLIDA");
        p.aplicarAbono(new BigDecimal("100"),LocalDate.of(2026,12,10));
        assertThat(p.getEstado()).isEqualTo("CUMPLIDA");
    }
    @Test void mementoConservaEstadoOriginalSinExponerSusCampos() {
        var p=promesa(); var recuerdo=p.capturar();
        p.reprogramar(new BigDecimal("120"),LocalDate.of(2026,12,9)); p.restaurar(recuerdo);
        assertThat(p.getMontoComprometido()).isEqualByComparingTo("100");
        assertThat(p.getFechaCompromiso()).isEqualTo(LocalDate.of(2026,12,8));
    }
    @Test void observerNotificaACadaSuscriptorUnaVez() {
        var recibidos=new ArrayList<String>();
        var bus=new EventosCobranza(List.of(e->recibidos.add("auditoria:"+e.tipo()),e->recibidos.add("bandeja:"+e.tipo())));
        bus.publicar(new EventoCobranza("mirko","PAGO","Confirmado"));
        assertThat(recibidos).containsExactly("auditoria:PAGO","bandeja:PAGO");
    }
}
