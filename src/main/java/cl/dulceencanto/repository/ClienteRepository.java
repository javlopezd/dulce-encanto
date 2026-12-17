package cl.dulceencanto.repository;

import cl.dulceencanto.dao.ClienteDAO;
import cl.dulceencanto.model.Cliente;
import java.util.List;

public class ClienteRepository {
    private final ClienteDAO clienteDAO;

    public ClienteRepository(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    public List<Cliente> obtenerTodos() { return clienteDAO.obtenerTodos(); }
    public void insertar(Cliente cliente) { clienteDAO.insertar(cliente); }
    public void actualizar(Cliente cliente) { clienteDAO.actualizar(cliente); }
    public void eliminar(int id) { clienteDAO.eliminar(id); }
}
