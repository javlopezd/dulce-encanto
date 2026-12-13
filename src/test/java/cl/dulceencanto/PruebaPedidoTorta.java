package cl.dulceencanto;

import cl.dulceencanto.model.Cliente;
import cl.dulceencanto.model.PedidoTorta;
import java.time.LocalDate;

public class PruebaPedidoTorta {
    public static void main(String[] args) {
        Cliente cliente = new Cliente("Javiera", "+5694067732", "javiera@gmail.com");
        PedidoTorta torta = new PedidoTorta(cliente, "Recibido",
                LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 8),
                "DE-20261208-001", 20, 2, true);

        System.out.println("Precio esperado: $48.000");
        System.out.println("Precio calculado: $" + torta.calcularPrecio());
        System.out.println("Días de preparación: " + torta.calcularTiempoPreparacion());
    }
}
