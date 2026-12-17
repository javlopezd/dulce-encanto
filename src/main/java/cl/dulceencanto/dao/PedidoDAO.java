package cl.dulceencanto.dao;

import cl.dulceencanto.model.Pedido;

import java.time.LocalDate;
import java.util.List;

public interface PedidoDAO {
    List<Pedido> obtenerTodos();
    void insertar(Pedido pedido);
    void actualizar(Pedido pedido);
    void eliminar(String codigo);
    int siguienteCorrelativo(LocalDate fecha);
}
