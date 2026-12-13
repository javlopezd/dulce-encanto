
package cl.dulceencanto;

import cl.dulceencanto.dao.ClienteDAOImpl;

public class PruebaClienteDAO {

    public static void main(String[] args) {

        ClienteDAOImpl dao = new ClienteDAOImpl();

        try {

            // Eliminar el cliente con ID 1
            dao.eliminar(1);

            System.out.println("Cliente eliminado correctamente.");

            // Consultar los clientes restantes
            System.out.println("Clientes registrados:");

            for (var cliente : dao.obtenerTodos()) {
                System.out.println(
                        cliente.getId() + " - " +
                                cliente.getNombre()
                );
            }

        } catch (Exception e) {
            System.out.println("Error al eliminar el cliente:");
            e.printStackTrace();
        }
    }
}
