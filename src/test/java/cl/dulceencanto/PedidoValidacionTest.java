package cl.dulceencanto;

import cl.dulceencanto.model.Cliente;
import cl.dulceencanto.model.Decoracion;
import cl.dulceencanto.model.EstadoPedido;
import cl.dulceencanto.model.Pedido;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PedidoValidacionTest {
    private static final LocalDate ENTREGA = LocalDate.of(2026, 12, 20);

    private Pedido pedido(String codigo, LocalDate entrega) {
        return Datos.torta(Datos.cliente(1), codigo, 20, 1, Decoracion.ESTANDAR, entrega);
    }

    @Test
    void aceptaCodigoValido() {
        assertEquals("DE-20261208-001", pedido("DE-20261208-001", ENTREGA).getCodigo());
    }

    @Test
    void rechazaCodigoConFormatoIncorrecto() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> pedido("PED-001", ENTREGA));
        assertTrue(error.getMessage().contains("DE-AAAAMMDD-###"));
        assertThrows(IllegalArgumentException.class, () -> pedido("DE-20261208-1", ENTREGA));
        assertThrows(IllegalArgumentException.class, () -> pedido("DE-20261208-000", ENTREGA));
    }

    @Test
    void rechazaCodigoConFechaDistintaAlRegistro() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> pedido("DE-20261209-001", ENTREGA));
        assertTrue(error.getMessage().contains("08/12/2026"));
    }

    @Test
    void rechazaEntregaAnteriorAlRegistro() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> pedido("DE-20261208-001", LocalDate.of(2026, 12, 7)));
        assertTrue(error.getMessage().startsWith("Fecha de entrega:"));
    }

    @Test
    void rechazaEntregaVacia() {
        assertThrows(IllegalArgumentException.class, () -> pedido("DE-20261208-001", null));
    }

    @Test
    void rechazaClienteVacio() {
        assertThrows(IllegalArgumentException.class, () -> Datos.torta(null, "DE-20261208-001", 20, 1, Decoracion.ESTANDAR, ENTREGA));
    }

    @Test
    void rechazaDescripcionLarga() {
        Pedido pedido = pedido("DE-20261208-001", ENTREGA);
        assertThrows(IllegalArgumentException.class, () -> pedido.setDescripcion("x".repeat(201)));
    }

    @Test
    void estadosAvanzanEnOrdenYSeDetienenEnElFinal() {
        Pedido pedido = pedido("DE-20261208-001", ENTREGA);
        assertEquals(EstadoPedido.RECIBIDO, pedido.getEstado());
        assertTrue(pedido.avanzarEstado());
        assertEquals(EstadoPedido.EN_PREPARACION, pedido.getEstado());
        assertTrue(pedido.avanzarEstado());
        assertEquals(EstadoPedido.LISTO_PARA_ENTREGAR, pedido.getEstado());
        assertTrue(pedido.avanzarEstado());
        assertEquals(EstadoPedido.ENTREGADO, pedido.getEstado());
        assertFalse(pedido.avanzarEstado());
        assertNull(pedido.getEstado().siguiente());
    }

    @Test
    void clienteAceptaDatosValidos() {
        Cliente cliente = new Cliente("  María José Pérez ", "912345678", "maria.perez@correo.cl");
        assertEquals("María José Pérez", cliente.getNombre());
    }

    @Test
    void clienteRechazaNombreIncompleto() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new Cliente("Camila", "+56912345678", "camila@correo.cl"));
        assertTrue(error.getMessage().startsWith("Nombre del cliente:"));
        assertThrows(IllegalArgumentException.class, () -> new Cliente("Camila 123", "+56912345678", "camila@correo.cl"));
        assertThrows(IllegalArgumentException.class, () -> new Cliente("", "+56912345678", "camila@correo.cl"));
    }

    @Test
    void clienteRechazaTelefonoInvalido() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new Cliente("Camila Soto", "12-34", "camila@correo.cl"));
        assertTrue(error.getMessage().startsWith("Teléfono:"));
        assertThrows(IllegalArgumentException.class, () -> new Cliente("Camila Soto", "+56 9 1234 5678", "camila@correo.cl"));
        assertThrows(IllegalArgumentException.class, () -> new Cliente("Camila Soto", "", "camila@correo.cl"));
    }

    @Test
    void clienteRechazaCorreoInvalido() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new Cliente("Camila Soto", "+56912345678", "camila.correo.cl"));
        assertTrue(error.getMessage().startsWith("Correo electrónico:"));
        assertThrows(IllegalArgumentException.class, () -> new Cliente("Camila Soto", "+56912345678", "camila@"));
        assertThrows(IllegalArgumentException.class, () -> new Cliente("Camila Soto", "+56912345678", "camila@correo"));
    }
}
