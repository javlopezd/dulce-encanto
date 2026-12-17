package cl.dulceencanto.repository;

import cl.dulceencanto.dao.PedidoDAO;
import cl.dulceencanto.model.Pedido;

import java.time.LocalDate;
import java.util.List;

public class PedidoRepository {

    private final PedidoDAO pedidoDAO;

    public PedidoRepository(PedidoDAO pedidoDAO) {
        this.pedidoDAO = pedidoDAO;
    }

    public List<Pedido> obtenerTodos() {
        return pedidoDAO.obtenerTodos();
    }

    public void insertar(Pedido pedido) {
        pedidoDAO.insertar(pedido);
    }

    public void actualizar(Pedido pedido) {
        pedidoDAO.actualizar(pedido);
    }

    public void eliminar(String codigo) {
        pedidoDAO.eliminar(codigo);
    }

    public int siguienteCorrelativo(LocalDate fecha) {
        return pedidoDAO.siguienteCorrelativo(fecha);
    }
}
