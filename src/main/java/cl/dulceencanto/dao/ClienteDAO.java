package cl.dulceencanto.dao;

import cl.dulceencanto.model.Cliente;
import java.util.List;

/** Contrato de persistencia de clientes. La implementación JDBC se desarrollará en la etapa DAO. */
public interface ClienteDAO {
    List<Cliente> obtenerTodos();
    void insertar(Cliente cliente);
    void actualizar(Cliente cliente);
    void eliminar(int id);
}
