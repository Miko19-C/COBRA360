package pe.edu.utp.cobra360;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import pe.edu.utp.cobra360.infrastructure.core.ExtractoCsvAdapter;
import pe.edu.utp.cobra360.domain.BusinessException;
class ExtractoCsvTest {
    private final ExtractoCsvAdapter adapter=new ExtractoCsvAdapter();
    private final String cabecera="referencia;id_deuda;id_promesa;monto_centavos;fecha\n";
    @Test void convierteCentavosSinPerderPrecisionYFechaEstricta() {
        var a=adapter.leer(cabecera+"BANCO-01;13;;12550;20261204").get(0);
        assertThat(a.monto()).isEqualByComparingTo("125.50");
        assertThat(a.fecha()).hasToString("2026-12-04");
        assertThat(a.promesa()).isNull();
        assertThat(a.referencia()).isEqualTo("CSV-BANCO-01");
    }
    @Test void rechazaReferenciasDuplicadasYFechasImposibles() {
        assertThatThrownBy(()->adapter.leer(cabecera+"R1;13;;100;20261204\nR1;13;;100;20261204")).isInstanceOf(BusinessException.class);
        assertThatThrownBy(()->adapter.leer(cabecera+"R1;13;;100;20260230")).isInstanceOf(BusinessException.class);
    }
    @Test void rechazaImportesFraccionadosEnCentavosYArchivosVacios() {
        assertThatThrownBy(()->adapter.leer(cabecera+"R1;13;;1.5;20261204")).isInstanceOf(BusinessException.class);
        assertThatThrownBy(()->adapter.leer(cabecera)).isInstanceOf(BusinessException.class);
    }
}
