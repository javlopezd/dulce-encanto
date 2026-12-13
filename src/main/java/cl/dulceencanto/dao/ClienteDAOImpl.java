
package cl.dulceencanto.dao;

import cl.dulceencanto.database.ConexionBD;
import cl.dulceencanto.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() {

        List<Cliente> clientes = new ArrayList<>();

        String sql = "SELECT * FROM clientes";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                Cliente cliente = new Cliente(
                        resultado.getString("nombre"),
                        resultado.getString("telefono"),
                        resultado.getString("correo")
                );

                cliente.setId(resultado.getInt("id_cliente"));

                clientes.add(cliente);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar clientes.", e);
        }

        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) {

        String sql = "INSERT INTO clientes (nombre, telefono, correo) VALUES (?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setString(1, cliente.getNombre());
            sentencia.setString(2, cliente.getTelefono());
            sentencia.setString(3, cliente.getCorreo());

            sentencia.executeUpdate();

            try (ResultSet resultado = sentencia.getGeneratedKeys()) {
                if (resultado.next()) {
                    cliente.setId(resultado.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar el cliente.", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) {

        String sql = "UPDATE clientes SET nombre = ?, telefono = ?, correo = ? WHERE id_cliente = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, cliente.getNombre());
            sentencia.setString(2, cliente.getTelefono());
            sentencia.setString(3, cliente.getCorreo());
            sentencia.setInt(4, cliente.getId());

            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el cliente.", e);
        }
    }

    @Override
    public void eliminar(int id) {

        String sql = "DELETE FROM clientes WHERE id_cliente = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);

            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar el cliente.", e);
        }
    }
}

