package cl.dulceencanto;

import cl.dulceencanto.dao.ClienteDAO;
import cl.dulceencanto.dao.PedidoDAO;
import cl.dulceencanto.model.Cliente;
import cl.dulceencanto.model.Decoracion;
import cl.dulceencanto.model.Pedido;
import cl.dulceencanto.model.PedidoCajaDulces;
import cl.dulceencanto.model.PedidoTorta;
import cl.dulceencanto.model.Presentacion;
import cl.dulceencanto.model.Variedad;
import cl.dulceencanto.repository.ClienteRepository;
import cl.dulceencanto.repository.PedidoRepository;
import cl.dulceencanto.service.PedidoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PedidoServiceTest {
    private static final LocalDate ENTREGA = LocalDate.of(2026, 12, 20);

    private final List<Pedido> pedidosEnMemoria = new ArrayList<>();
    private final List<Cliente> clientesEnMemoria = new ArrayList<>();
    private PedidoService servicio;

    @BeforeEach
    void preparar() {
        PedidoDAO pedidoDAO = new PedidoDAO() {
            @Override public List<Pedido> obtenerTodos() { return new ArrayList<>(pedidosEnMemoria); }
            @Override public void insertar(Pedido pedido) { pedidosEnMemoria.add(pedido); }
            @Override public void actualizar(Pedido pedido) { }
            @Override public void eliminar(String codigo) { pedidosEnMemoria.removeIf(p -> p.getCodigo().equals(codigo)); }
            @Override public int siguienteCorrelativo(LocalDate fecha) {
                String prefijo = "DE-" + fecha.toString().replace("-", "") + "-";
                return (int) pedidosEnMemoria.stream().filter(p -> p.getCodigo().startsWith(prefijo)).count() + 1;
            }
        };
        ClienteDAO clienteDAO = new ClienteDAO() {
            @Override public List<Cliente> obtenerTodos() { return new ArrayList<>(clientesEnMemoria); }
            @Override public void insertar(Cliente cliente) { cliente.setId(clientesEnMemoria.size() + 1); clientesEnMemoria.add(cliente); }
            @Override public void actualizar(Cliente cliente) { }
            @Override public void eliminar(int id) { }
        };
        servicio = new PedidoService(new PedidoRepository(pedidoDAO), new ClienteRepository(clienteDAO));
    }

    private PedidoTorta nuevaTorta(Cliente cliente) {
        return Datos.torta(cliente, servicio.generarCodigo(Datos.REGISTRO), 20, 2, Decoracion.ESPECIAL, ENTREGA);
    }

    @Test
    void generaCodigosCorrelativosPorFecha() {
        assertEquals("DE-20261208-001", servicio.generarCodigo(Datos.REGISTRO));
        Cliente cliente = Datos.cliente(0);
        servicio.registrar(nuevaTorta(cliente));
        assertEquals("DE-20261208-002", servicio.generarCodigo(Datos.REGISTRO));
        assertEquals("DE-20261209-001", servicio.generarCodigo(Datos.REGISTRO.plusDays(1)));
    }

    @Test
    void registrarClienteNuevoLoGuardaYAsignaId() {
        Cliente cliente = Datos.cliente(0);
        servicio.registrar(nuevaTorta(cliente));
        assertEquals(1, clientesEnMemoria.size());
        assertEquals(1, cliente.getId());
        assertEquals(1, pedidosEnMemoria.size());
    }

    @Test
    void registrarConClienteExistenteNoLoDuplica() {
        Cliente cliente = Datos.cliente(0);
        servicio.registrar(nuevaTorta(cliente));
        servicio.registrar(nuevaTorta(cliente));
        assertEquals(1, clientesEnMemoria.size());
        assertEquals(2, pedidosEnMemoria.size());
    }

    @Test
    void fechaMinimaEsRegistroMasTiempoDePreparacion() {
        PedidoTorta torta = nuevaTorta(Datos.cliente(1));
        assertEquals(4, torta.calcularTiempoPreparacion());
        assertEquals(LocalDate.of(2026, 12, 12), servicio.calcularFechaMinimaEntrega(torta));
    }

    @Test
    void aceptaEntregaExactamenteEnLaFechaMinima() {
        PedidoTorta torta = Datos.torta(Datos.cliente(1), "DE-20261208-001", 20, 2, Decoracion.ESPECIAL, LocalDate.of(2026, 12, 12));
        servicio.validarFechaEntrega(torta, torta.getFechaEntrega());
    }

    @Test
    void rechazaEntregaConPreparacionInsuficiente() {
        PedidoTorta torta = Datos.torta(Datos.cliente(1), "DE-20261208-001", 20, 2, Decoracion.ESPECIAL, LocalDate.of(2026, 12, 11));
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(torta));
        assertTrue(error.getMessage().contains("4 día(s)"));
        assertTrue(error.getMessage().contains("12/12/2026"));
        assertEquals(0, pedidosEnMemoria.size());
        assertEquals(0, clientesEnMemoria.size());
    }

    @Test
    void cajaConPocoTiempoSeRechazaYConSuficienteSeAcepta() {
        PedidoCajaDulces rapida = Datos.caja(Datos.cliente(1), "DE-20261208-001", 12, Variedad.SURTIDOS, Presentacion.SENCILLA, LocalDate.of(2026, 12, 9));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(rapida));
        PedidoCajaDulces conTiempo = Datos.caja(Datos.cliente(1), "DE-20261208-001", 12, Variedad.SURTIDOS, Presentacion.SENCILLA, LocalDate.of(2026, 12, 10));
        servicio.registrar(conTiempo);
        assertEquals(1, pedidosEnMemoria.size());
    }

    @Test
    void noRegistraCodigoRepetido() {
        Cliente cliente = Datos.cliente(1);
        servicio.registrar(Datos.torta(cliente, "DE-20261208-001", 20, 2, Decoracion.ESPECIAL, ENTREGA));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(Datos.torta(cliente, "DE-20261208-001", 20, 2, Decoracion.ESPECIAL, ENTREGA)));
    }

    @Test
    void sinDescuentoConMenosDeTresPedidos() {
        Cliente cliente = Datos.cliente(0);
        servicio.registrar(nuevaTorta(cliente));
        servicio.registrar(nuevaTorta(cliente));
        for (Pedido pedido : servicio.listarPedidos()) {
            assertEquals(0, pedido.getPorcentajeDescuento());
            assertEquals(43_000, pedido.getPrecio());
        }
    }

    @Test
    void conTresPedidosCadaUnoRecibeDiezPorCiento() {
        Cliente cliente = Datos.cliente(0);
        for (int i = 0; i < 3; i++) {
            servicio.registrar(nuevaTorta(cliente));
        }
        for (Pedido pedido : servicio.listarPedidos()) {
            assertEquals(0.10, pedido.getPorcentajeDescuento());
            assertEquals(38_700, pedido.getPrecio());
            assertEquals(43_000, pedido.getPrecioBase());
        }
    }

    @Test
    void alEliminarUnPedidoElDescuentoDejaDeAplicarse() {
        Cliente cliente = Datos.cliente(0);
        for (int i = 0; i < 3; i++) {
            servicio.registrar(nuevaTorta(cliente));
        }
        servicio.eliminar(servicio.listarPedidos().get(0));
        List<Pedido> restantes = servicio.listarPedidos();
        assertEquals(2, restantes.size());
        for (Pedido pedido : restantes) {
            assertEquals(0, pedido.getPorcentajeDescuento());
            assertEquals(43_000, pedido.getPrecio());
        }
    }

    @Test
    void alAgregarElTercerPedidoSeActualizanLosAnteriores() {
        Cliente cliente = Datos.cliente(0);
        servicio.registrar(nuevaTorta(cliente));
        servicio.registrar(nuevaTorta(cliente));
        assertEquals(43_000, servicio.listarPedidos().get(0).getPrecio());
        servicio.registrar(nuevaTorta(cliente));
        for (Pedido pedido : servicio.listarPedidos()) {
            assertEquals(38_700, pedido.getPrecio());
        }
    }

    @Test
    void elDescuentoSeCalculaPorClienteSinAfectarAOtros() {
        Cliente ana = new Cliente("Ana Pérez", "+56911111111", "ana@correo.cl");
        Cliente beto = new Cliente("Beto Rojas", "+56922222222", "beto@correo.cl");
        for (int i = 0; i < 3; i++) {
            servicio.registrar(nuevaTorta(ana));
        }
        servicio.registrar(nuevaTorta(beto));
        for (Pedido pedido : servicio.listarPedidos()) {
            double esperado = pedido.getCliente().getId() == ana.getId() ? 38_700 : 43_000;
            assertEquals(esperado, pedido.getPrecio());
        }
    }
}
