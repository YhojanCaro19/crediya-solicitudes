package co.com.crediya.solicitudes.domain;

import co.com.crediya.solicitudes.TestData;
import co.com.crediya.solicitudes.domain.exception.ValidacionException;
import co.com.crediya.solicitudes.domain.model.CalculadoraCuota;
import co.com.crediya.solicitudes.domain.model.EstadoSolicitud;
import co.com.crediya.solicitudes.domain.model.FiltroSolicitudes;
import co.com.crediya.solicitudes.domain.model.Pagina;
import co.com.crediya.solicitudes.domain.model.PrestamoAprobado;
import co.com.crediya.solicitudes.domain.model.Solicitud;
import co.com.crediya.solicitudes.domain.model.SolicitudValidador;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DominioTest {

    @Test
    void calculaLaCuotaConLaFormulaDeAmortizacion() {
        // 1.000.000 al 1% mensual a 12 meses = 88.848,79
        assertThat(CalculadoraCuota.cuotaMensual(new BigDecimal("1000000"), BigDecimal.ONE, 12))
                .isEqualByComparingTo("88848.79");
    }

    @Test
    void cuotaSinInteresesEsMontoEntrePlazo() {
        assertThat(CalculadoraCuota.cuotaMensual(new BigDecimal("1200000"), BigDecimal.ZERO, 12))
                .isEqualByComparingTo("100000.00");
        assertThatThrownBy(() -> CalculadoraCuota.cuotaMensual(BigDecimal.TEN, BigDecimal.ONE, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void prestamoAprobadoCalculaSuCuota() {
        var aprobado = new PrestamoAprobado("a@b.co", new BigDecimal("1000000"), 12, BigDecimal.ONE);
        assertThat(aprobado.cuotaMensual()).isEqualByComparingTo("88848.79");
    }

    @Test
    void validaLaSolicitud() {
        assertThatCode(() -> SolicitudValidador.validar(TestData.solicitudNueva())).doesNotThrowAnyException();

        var vacia = new Solicitud(null, null, null, null, " ", null, null, null);
        assertThatThrownBy(() -> SolicitudValidador.validar(vacia))
                .isInstanceOf(ValidacionException.class)
                .satisfies(e -> assertThat(((ValidacionException) e).getErrores()).hasSize(4));

        var fueraDeRango = new Solicitud(null, BigDecimal.ZERO, 400, null, "123", 1L, null, null);
        assertThatThrownBy(() -> SolicitudValidador.validar(fueraDeRango))
                .satisfies(e -> assertThat(((ValidacionException) e).getErrores()).hasSize(2));
    }

    @Test
    void nuevaSolicitudQuedaPendienteDeRevision() {
        Solicitud nueva = TestData.solicitudNueva().nuevaPara("x@y.co");
        assertThat(nueva.estado()).isEqualTo(EstadoSolicitud.PENDIENTE_REVISION);
        assertThat(nueva.email()).isEqualTo("x@y.co");
        assertThat(nueva.fechaCreacion()).isNotNull();
    }

    @Test
    void estados() {
        assertThat(EstadoSolicitud.desdeId(4)).isEqualTo(EstadoSolicitud.APROBADA);
        assertThat(EstadoSolicitud.PARA_REVISION).doesNotContain(EstadoSolicitud.APROBADA);
        assertThatThrownBy(() -> EstadoSolicitud.desdeId(9)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void filtroPorDefectoUsaLosTresEstadosDeRevision() {
        var filtro = new FiltroSolicitudes(null, " Juan@Correo.com ", null, 2, 10);
        assertThat(filtro.estados()).hasSize(3);
        assertThat(filtro.email()).isEqualTo("juan@correo.com");
        assertThat(filtro.desplazamiento()).isEqualTo(20);
        assertThat(new FiltroSolicitudes(EstadoSolicitud.RECHAZADA, "", null, 0, 5).estados())
                .containsExactly(EstadoSolicitud.RECHAZADA);
    }

    @Test
    void filtroRechazaValoresInvalidos() {
        assertThatThrownBy(() -> new FiltroSolicitudes(null, null, null, -1, 10))
                .isInstanceOf(ValidacionException.class);
        assertThatThrownBy(() -> new FiltroSolicitudes(null, null, null, 0, 51))
                .isInstanceOf(ValidacionException.class);
        assertThatThrownBy(() -> new FiltroSolicitudes(EstadoSolicitud.APROBADA, null, null, 0, 10))
                .isInstanceOf(ValidacionException.class);
    }

    @Test
    void paginaCalculaElTotalDePaginas() {
        assertThat(Pagina.de(List.of(), 0, 10, 21).totalPaginas()).isEqualTo(3);
        assertThat(Pagina.de(List.of(), 0, 10, 0).totalPaginas()).isZero();
    }

    @Test
    void tipoPrestamoValidaElRangoDeMonto() {
        var tipo = TestData.libreInversion();
        assertThat(tipo.permiteMonto(new BigDecimal("1000000"))).isTrue();
        assertThat(tipo.permiteMonto(new BigDecimal("999999"))).isFalse();
        assertThat(tipo.permiteMonto(new BigDecimal("50000001"))).isFalse();
    }
}
