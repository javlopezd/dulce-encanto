package cl.dulceencanto;

import cl.dulceencanto.model.Cliente;
import cl.dulceencanto.model.Decoracion;
import cl.dulceencanto.model.EstadoPedido;
import cl.dulceencanto.model.PedidoCajaDulces;
import cl.dulceencanto.model.PedidoTorta;
import cl.dulceencanto.model.Presentacion;
import cl.dulceencanto.model.Relleno;
import cl.dulceencanto.model.Variedad;

import java.time.LocalDate;

public final class Datos {
    public static final LocalDate REGISTRO = LocalDate.of(2026, 12, 8);

    private Datos() { }

    public static Cliente cliente(int id) {
        Cliente cliente = new Cliente("Camila Soto", "+56912345678", "camila@correo.cl");
        cliente.setId(id);
        return cliente;
    }

    public static PedidoTorta torta(Cliente cliente, String codigo, int porciones, int pisos, Decoracion decoracion, LocalDate entrega) {
        return new PedidoTorta(cliente, EstadoPedido.RECIBIDO, entrega, REGISTRO, codigo, "",
                porciones, pisos, Relleno.MANJAR, decoracion);
    }

    public static PedidoCajaDulces caja(Cliente cliente, String codigo, int unidades, Variedad variedad, Presentacion presentacion, LocalDate entrega) {
        return new PedidoCajaDulces(cliente, EstadoPedido.RECIBIDO, entrega, REGISTRO, codigo, "",
                unidades, variedad, presentacion);
    }
}
