package cl.dulceencanto;

import cl.dulceencanto.model.Decoracion;
import cl.dulceencanto.model.PedidoTorta;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PedidoTortaTest {
    private static final LocalDate ENTREGA = LocalDate.of(2026, 12, 20);

    private PedidoTorta torta(int porciones, int pisos, Decoracion decoracion) {
        return Datos.torta(Datos.cliente(1), "DE-20261208-001", porciones, pisos, decoracion, ENTREGA);
    }

    @Test
    void precioMinimo() {
        assertEquals(22_000, torta(10, 1, Decoracion.ESTANDAR).calcularPrecio());
    }

    @Test
    void precioConPisosYDecoracionEspecial() {
        assertEquals(43_000, torta(20, 2, Decoracion.ESPECIAL).calcularPrecio());
    }

    @Test
    void precioMaximo() {
        assertEquals(10_000 + 40 * 1_200 + 2 * 5_000 + 4_000, torta(40, 3, Decoracion.ESPECIAL).calcularPrecio());
    }

    @Test
    void tiempoBaseEsDosDias() {
        assertEquals(2, torta(10, 1, Decoracion.ESTANDAR).calcularTiempoPreparacion());
    }

    @Test
    void tiempoNoSumaConVeintePorciones() {
        assertEquals(2, torta(20, 1, Decoracion.ESTANDAR).calcularTiempoPreparacion());
    }

    @Test
    void tiempoSumaUnDiaConMasDeVeintePorciones() {
        assertEquals(3, torta(21, 1, Decoracion.ESTANDAR).calcularTiempoPreparacion());
    }

    @Test
    void tiempoSumaUnDiaPorCadaPisoAdicional() {
        assertEquals(3, torta(10, 2, Decoracion.ESTANDAR).calcularTiempoPreparacion());
        assertEquals(4, torta(10, 3, Decoracion.ESTANDAR).calcularTiempoPreparacion());
    }

    @Test
    void tiempoSumaUnDiaConDecoracionEspecial() {
        assertEquals(3, torta(10, 1, Decoracion.ESPECIAL).calcularTiempoPreparacion());
    }

    @Test
    void tiempoMaximoEsSeisDias() {
        assertEquals(6, torta(40, 3, Decoracion.ESPECIAL).calcularTiempoPreparacion());
    }

    @Test
    void rechazaPorcionesFueraDeRango() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> torta(9, 1, Decoracion.ESTANDAR));
        assertEquals("Porciones: ingrese un número entero entre 10 y 40 (ejemplo: 20).", error.getMessage());
        assertThrows(IllegalArgumentException.class, () -> torta(41, 1, Decoracion.ESTANDAR));
    }

    @Test
    void rechazaPisosFueraDeRango() {
        assertThrows(IllegalArgumentException.class, () -> torta(20, 0, Decoracion.ESTANDAR));
        assertThrows(IllegalArgumentException.class, () -> torta(20, 4, Decoracion.ESTANDAR));
    }

    @Test
    void rechazaDecoracionVacia() {
        assertThrows(IllegalArgumentException.class, () -> torta(20, 1, null));
    }
}
