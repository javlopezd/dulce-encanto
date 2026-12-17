package cl.dulceencanto.dao;

import cl.dulceencanto.model.Cliente;
import java.util.List;

public interface ClienteDAO {
    List<Cliente> obtenerTodos();
    void insertar(Cliente cliente);
    void actualizar(Cliente cliente);
    void eliminar(int id);
}
