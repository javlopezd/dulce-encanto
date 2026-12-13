package cl.dulceencanto;

import cl.dulceencanto.model.Cliente;
import cl.dulceencanto.model.PedidoCajaDulces;
import java.time.LocalDate;

public class PruebaPedidoCajaDulces {
    public static void main(String[] args) {
        Cliente cliente = new Cliente("Javiera", "+5694067732", "javiera@gmail.com");
        PedidoCajaDulces caja = new PedidoCajaDulces(cliente, "Recibido",
                LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 8),
                "DE-20261208-002", 12, false, true);

        System.out.println("Precio calculado: $" + caja.calcularPrecio());
        System.out.println("Días de preparación: " + caja.calcularTiempoPreparacion());
    }
}
