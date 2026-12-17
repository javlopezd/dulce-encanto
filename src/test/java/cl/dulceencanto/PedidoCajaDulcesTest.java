package cl.dulceencanto;

import cl.dulceencanto.model.PedidoCajaDulces;
import cl.dulceencanto.model.Presentacion;
import cl.dulceencanto.model.Variedad;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PedidoCajaDulcesTest {
    private static final LocalDate ENTREGA = LocalDate.of(2026, 12, 20);

    private PedidoCajaDulces caja(int unidades, Variedad variedad, Presentacion presentacion) {
        return Datos.caja(Datos.cliente(1), "DE-20261208-002", unidades, variedad, presentacion, ENTREGA);
    }

    @Test
    void precioSencillo() {
        assertEquals(7_800, caja(6, Variedad.BROWNIES, Presentacion.SENCILLA).calcularPrecio());
    }

    @Test
    void precioPremium() {
        assertEquals(18_100, caja(12, Variedad.SURTIDOS, Presentacion.PREMIUM).calcularPrecio());
    }

    @Test
    void tiempoBaseEsUnDia() {
        assertEquals(1, caja(12, Variedad.CUPCAKES, Presentacion.SENCILLA).calcularTiempoPreparacion());
    }

    @Test
    void tiempoSumaUnDiaConMasDeDocenaUnidades() {
        assertEquals(2, caja(13, Variedad.CUPCAKES, Presentacion.SENCILLA).calcularTiempoPreparacion());
    }

    @Test
    void tiempoSumaUnDiaConSurtidos() {
        assertEquals(2, caja(12, Variedad.SURTIDOS, Presentacion.SENCILLA).calcularTiempoPreparacion());
    }

    @Test
    void tiempoMaximoEsTresDias() {
        assertEquals(3, caja(24, Variedad.SURTIDOS, Presentacion.PREMIUM).calcularTiempoPreparacion());
    }

    @Test
    void rechazaUnidadesFueraDeRango() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> caja(5, Variedad.ALFAJORES, Presentacion.SENCILLA));
        assertEquals("Unidades: ingrese un número entero entre 6 y 24 (ejemplo: 12).", error.getMessage());
        assertThrows(IllegalArgumentException.class, () -> caja(25, Variedad.ALFAJORES, Presentacion.SENCILLA));
    }
}
