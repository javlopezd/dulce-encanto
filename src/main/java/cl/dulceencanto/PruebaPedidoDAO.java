package cl.dulceencanto;

import cl.dulceencanto.dao.ClienteDAOImpl;
import cl.dulceencanto.dao.PedidoDAOImpl;
import cl.dulceencanto.model.Cliente;
import cl.dulceencanto.model.Pedido;
import cl.dulceencanto.model.PedidoCajaDulces;
import cl.dulceencanto.model.PedidoTorta;
import cl.dulceencanto.repository.ClienteRepository;
import cl.dulceencanto.repository.PedidoRepository;
import cl.dulceencanto.service.PedidoService;

import java.time.LocalDate;

public class PruebaPedidoDAO {

    public static void main(String[] args) {

        ClienteRepository clienteRepository = new ClienteRepository(new ClienteDAOImpl());
        PedidoRepository pedidoRepository = new PedidoRepository(new PedidoDAOImpl());
        PedidoService pedidoService = new PedidoService();

        Cliente cliente = new Cliente("Camila Soto", "+56912345678", "camila@correo.cl");
        clienteRepository.insertar(cliente);

        LocalDate hoy = LocalDate.now();

        PedidoTorta torta = new PedidoTorta(
                cliente,
                Pedido.RECIBIDO,
                hoy.plusDays(5),
                hoy,
                "PED-001",
                20,
                2,
                true
        );
        pedidoService.validarFechaEntrega(torta, torta.getFechaEntrega());
        pedidoRepository.insertar(torta);

        PedidoCajaDulces caja = new PedidoCajaDulces(
                cliente,
                Pedido.RECIBIDO,
                hoy.plusDays(3),
                hoy,
                "PED-002",
                12,
                true,
                true
        );
        pedidoService.validarFechaEntrega(caja, caja.getFechaEntrega());
        pedidoRepository.insertar(caja);

        System.out.println("--- Pedidos registrados ---");
        for (Pedido p : pedidoRepository.obtenerTodos()) {
            System.out.println(p.getCodigo() + " | Cliente: " + p.getCliente().getNombre() + " | Estado: " + p.getEstado() + " | Precio: $" + p.getPrecio());
        }

        torta.avanzarEstado();
        pedidoRepository.actualizar(torta);

        pedidoRepository.eliminar("PED-002");

        System.out.println("--- Pedidos tras actualizar PED-001 y eliminar PED-002 ---");
        for (Pedido p : pedidoRepository.obtenerTodos()) {
            System.out.println(p.getCodigo() + " | Cliente: " + p.getCliente().getNombre() + " | Estado: " + p.getEstado() + " | Precio: $" + p.getPrecio());
        }
    }
}