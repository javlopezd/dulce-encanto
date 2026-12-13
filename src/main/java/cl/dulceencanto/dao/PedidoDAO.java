package cl.dulceencanto.dao;

import cl.dulceencanto.model.Pedido;
import java.util.List;

/** Contrato de persistencia de pedidos. */
public interface PedidoDAO {
    List<Pedido> obtenerTodos();
    void insertar(Pedido pedido);
    void actualizar(Pedido pedido);
    void eliminar(String codigo);
}
