package cl.dulceencanto.service;

import cl.dulceencanto.model.Cliente;
import cl.dulceencanto.model.Pedido;
import cl.dulceencanto.repository.ClienteRepository;
import cl.dulceencanto.repository.PedidoRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PedidoService {
    public static final int MINIMO_PEDIDOS_PARA_DESCUENTO = 3;
    public static final double PORCENTAJE_DESCUENTO = 0.10;

    private static final DateTimeFormatter FECHA_MENSAJE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;

    public PedidoService(PedidoRepository pedidoRepository, ClienteRepository clienteRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
    }

    public List<Pedido> listarPedidos() {
        List<Pedido> pedidos = pedidoRepository.obtenerTodos();
        aplicarDescuentos(pedidos);
        return pedidos;
    }

    public List<Cliente> listarClientes() {
        return clienteRepository.obtenerTodos();
    }

    public String generarCodigo(LocalDate fechaRegistro) {
        int correlativo = pedidoRepository.siguienteCorrelativo(fechaRegistro);
        if (correlativo > 999) {
            throw new IllegalStateException("Se alcanzó el máximo de 999 pedidos para el " + fechaRegistro.format(FECHA_MENSAJE) + ".");
        }
        return String.format("DE-%s-%03d", fechaRegistro.format(DateTimeFormatter.BASIC_ISO_DATE), correlativo);
    }

    public LocalDate calcularFechaMinimaEntrega(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido es obligatorio.");
        }
        return pedido.getFechaRegistro().plusDays(pedido.calcularTiempoPreparacion());
    }

    public void validarFechaEntrega(Pedido pedido, LocalDate fechaSolicitada) {
        LocalDate minima = calcularFechaMinimaEntrega(pedido);
        if (fechaSolicitada == null || fechaSolicitada.isBefore(minima)) {
            throw new IllegalArgumentException(
                    "Fecha de entrega: este pedido necesita " + pedido.calcularTiempoPreparacion() +
                    " día(s) de preparación y se registra el " + pedido.getFechaRegistro().format(FECHA_MENSAJE) +
                    ". Elija el " + minima.format(FECHA_MENSAJE) + " o una fecha posterior.");
        }
    }

    public void registrar(Pedido pedido) {
        validarFechaEntrega(pedido, pedido.getFechaEntrega());
        boolean codigoRepetido = pedidoRepository.obtenerTodos().stream()
                .anyMatch(existente -> existente.getCodigo().equals(pedido.getCodigo()));
        if (codigoRepetido) {
            throw new IllegalArgumentException("Código del pedido: ya existe " + pedido.getCodigo() + ". Cierre el formulario y vuelva a abrirlo para generar uno nuevo.");
        }
        if (pedido.getCliente().getId() == 0) {
            clienteRepository.insertar(pedido.getCliente());
        }
        pedidoRepository.insertar(pedido);
    }

    public void actualizar(Pedido pedido) {
        validarFechaEntrega(pedido, pedido.getFechaEntrega());
        pedidoRepository.actualizar(pedido);
    }

    public void eliminar(Pedido pedido) {
        pedidoRepository.eliminar(pedido.getCodigo());
    }

    public boolean avanzarEstado(Pedido pedido) {
        if (!pedido.avanzarEstado()) {
            return false;
        }
        pedidoRepository.actualizar(pedido);
        return true;
    }

    public void aplicarDescuentos(List<Pedido> pedidos) {
        Map<Integer, Integer> pedidosPorCliente = new HashMap<>();
        for (Pedido pedido : pedidos) {
            pedidosPorCliente.merge(pedido.getCliente().getId(), 1, Integer::sum);
        }
        for (Pedido pedido : pedidos) {
            int cantidad = pedidosPorCliente.get(pedido.getCliente().getId());
            pedido.setPorcentajeDescuento(cantidad >= MINIMO_PEDIDOS_PARA_DESCUENTO ? PORCENTAJE_DESCUENTO : 0);
        }
    }
}
