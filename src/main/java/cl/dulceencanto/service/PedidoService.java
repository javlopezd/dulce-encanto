package cl.dulceencanto.service;

import cl.dulceencanto.model.Pedido;
import java.time.LocalDate;

/** Reglas del negocio que no pertenecen a la interfaz gráfica. */
public class PedidoService {
    public LocalDate calcularFechaMinimaEntrega(Pedido pedido) {
        if (pedido == null) throw new IllegalArgumentException("El pedido es obligatorio.");
        return pedido.getFechaRegistro().plusDays(pedido.calcularTiempoPreparacion());
    }

    public void validarFechaEntrega(Pedido pedido, LocalDate fechaSolicitada) {
        LocalDate minima = calcularFechaMinimaEntrega(pedido);
        if (fechaSolicitada == null || fechaSolicitada.isBefore(minima)) {
            throw new IllegalArgumentException("La fecha de entrega debe ser igual o posterior a " + minima + ".");
        }
    }
}
