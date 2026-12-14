package cl.dulceencanto.dao;

import cl.dulceencanto.database.ConexionBD;
import cl.dulceencanto.model.Cliente;
import cl.dulceencanto.model.Pedido;
import cl.dulceencanto.model.PedidoCajaDulces;
import cl.dulceencanto.model.PedidoTorta;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAOImpl implements PedidoDAO {

    @Override
    public List<Pedido> obtenerTodos() {

        List<Pedido> pedidos = new ArrayList<>();

        String sql = "SELECT p.*, c.nombre, c.telefono, c.correo " +
                "FROM pedidos p " +
                "INNER JOIN clientes c ON p.id_cliente = c.id_cliente";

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

                String codigo = resultado.getString("codigo");
                String tipoPedido = resultado.getString("tipo_pedido");
                String estado = resultado.getString("estado");
                LocalDate fechaRegistro = resultado.getDate("fecha_registro").toLocalDate();
                LocalDate fechaEntrega = resultado.getDate("fecha_entrega").toLocalDate();

                Pedido pedido;

                if ("TORTA".equalsIgnoreCase(tipoPedido)) {
                    int porciones = resultado.getInt("porciones");
                    int pisos = resultado.getInt("pisos");
                    boolean decoracionEspecial = resultado.getBoolean("decoracion_especial");

                    pedido = new PedidoTorta(
                            cliente,
                            estado,
                            fechaEntrega,
                            fechaRegistro,
                            codigo,
                            porciones,
                            pisos,
                            decoracionEspecial
                    );
                } else {
                    int unidades = resultado.getInt("unidades");
                    boolean variedad = resultado.getBoolean("variedad");
                    boolean presentacionPremium = resultado.getBoolean("presentacion_premium");

                    pedido = new PedidoCajaDulces(
                            cliente,
                            estado,
                            fechaEntrega,
                            fechaRegistro,
                            codigo,
                            unidades,
                            variedad,
                            presentacionPremium
                    );
                }

                pedidos.add(pedido);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar pedidos.", e);
        }

        return pedidos;
    }

    @Override
    public void insertar(Pedido pedido) {

        String sql = "INSERT INTO pedidos (" +
                "codigo, id_cliente, tipo_pedido, estado, fecha_registro, fecha_entrega, precio, " +
                "porciones, pisos, decoracion_especial, unidades, variedad, presentacion_premium" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, pedido.getCodigo());
            sentencia.setInt(2, pedido.getCliente().getId());
            sentencia.setString(4, pedido.getEstado());
            sentencia.setDate(5, Date.valueOf(pedido.getFechaRegistro()));
            sentencia.setDate(6, Date.valueOf(pedido.getFechaEntrega()));
            sentencia.setDouble(7, pedido.getPrecio());

            if (pedido instanceof PedidoTorta) {
                PedidoTorta torta = (PedidoTorta) pedido;
                sentencia.setString(3, "TORTA");
                sentencia.setInt(8, torta.getPorciones());
                sentencia.setInt(9, torta.getPisos());
                sentencia.setBoolean(10, torta.isDecoracionEspecial());
                sentencia.setNull(11, Types.INTEGER);
                sentencia.setNull(12, Types.BOOLEAN);
                sentencia.setNull(13, Types.BOOLEAN);
            } else if (pedido instanceof PedidoCajaDulces) {
                PedidoCajaDulces caja = (PedidoCajaDulces) pedido;
                sentencia.setString(3, "CAJA_DULCES");
                sentencia.setNull(8, Types.INTEGER);
                sentencia.setNull(9, Types.INTEGER);
                sentencia.setNull(10, Types.BOOLEAN);
                sentencia.setInt(11, caja.getUnidades());
                sentencia.setBoolean(12, caja.isVariedad());
                sentencia.setBoolean(13, caja.isPresentacionPremium());
            } else {
                throw new IllegalArgumentException("Tipo de pedido no soportado.");
            }

            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar el pedido.", e);
        }
    }

    @Override
    public void actualizar(Pedido pedido) {

        String sql = "UPDATE pedidos SET " +
                "id_cliente = ?, tipo_pedido = ?, estado = ?, fecha_registro = ?, fecha_entrega = ?, precio = ?, " +
                "porciones = ?, pisos = ?, decoracion_especial = ?, unidades = ?, variedad = ?, presentacion_premium = ? " +
                "WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, pedido.getCliente().getId());
            sentencia.setString(3, pedido.getEstado());
            sentencia.setDate(4, Date.valueOf(pedido.getFechaRegistro()));
            sentencia.setDate(5, Date.valueOf(pedido.getFechaEntrega()));
            sentencia.setDouble(6, pedido.getPrecio());

            if (pedido instanceof PedidoTorta) {
                PedidoTorta torta = (PedidoTorta) pedido;
                sentencia.setString(2, "TORTA");
                sentencia.setInt(7, torta.getPorciones());
                sentencia.setInt(8, torta.getPisos());
                sentencia.setBoolean(9, torta.isDecoracionEspecial());
                sentencia.setNull(10, Types.INTEGER);
                sentencia.setNull(11, Types.BOOLEAN);
                sentencia.setNull(12, Types.BOOLEAN);
            } else if (pedido instanceof PedidoCajaDulces) {
                PedidoCajaDulces caja = (PedidoCajaDulces) pedido;
                sentencia.setString(2, "CAJA_DULCES");
                sentencia.setNull(7, Types.INTEGER);
                sentencia.setNull(8, Types.INTEGER);
                sentencia.setNull(9, Types.BOOLEAN);
                sentencia.setInt(10, caja.getUnidades());
                sentencia.setBoolean(11, caja.isVariedad());
                sentencia.setBoolean(12, caja.isPresentacionPremium());
            } else {
                throw new IllegalArgumentException("Tipo de pedido no soportado.");
            }

            sentencia.setString(13, pedido.getCodigo());

            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el pedido.", e);
        }
    }

    @Override
    public void eliminar(String codigo) {

        String sql = "DELETE FROM pedidos WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, codigo);

            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar el pedido.", e);
        }
    }
}