package cl.dulceencanto.dao;

import cl.dulceencanto.database.ConexionBD;
import cl.dulceencanto.model.Cliente;
import cl.dulceencanto.model.Decoracion;
import cl.dulceencanto.model.EstadoPedido;
import cl.dulceencanto.model.Pedido;
import cl.dulceencanto.model.PedidoCajaDulces;
import cl.dulceencanto.model.PedidoTorta;
import cl.dulceencanto.model.Presentacion;
import cl.dulceencanto.model.Relleno;
import cl.dulceencanto.model.Variedad;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAOImpl implements PedidoDAO {

    private static final String TORTA = "TORTA";
    private static final String CAJA_DULCES = "CAJA_DULCES";

    @Override
    public List<Pedido> obtenerTodos() {
        List<Pedido> pedidos = new ArrayList<>();
        String sql = "SELECT p.*, c.nombre, c.telefono, c.correo " +
                "FROM pedidos p " +
                "INNER JOIN clientes c ON p.id_cliente = c.id_cliente " +
                "ORDER BY p.codigo";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                pedidos.add(mapearPedido(resultado));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar pedidos.", e);
        }

        return pedidos;
    }

    private Pedido mapearPedido(ResultSet resultado) throws SQLException {
        Cliente cliente = new Cliente(
                resultado.getString("nombre"),
                resultado.getString("telefono"),
                resultado.getString("correo")
        );
        cliente.setId(resultado.getInt("id_cliente"));

        String codigo = resultado.getString("codigo");
        EstadoPedido estado = EstadoPedido.valueOf(resultado.getString("estado"));
        LocalDate fechaRegistro = resultado.getDate("fecha_registro").toLocalDate();
        LocalDate fechaEntrega = resultado.getDate("fecha_entrega").toLocalDate();
        String descripcion = resultado.getString("descripcion");

        if (TORTA.equals(resultado.getString("tipo_pedido"))) {
            return new PedidoTorta(
                    cliente, estado, fechaEntrega, fechaRegistro, codigo, descripcion,
                    resultado.getInt("porciones"),
                    resultado.getInt("pisos"),
                    Relleno.valueOf(resultado.getString("relleno")),
                    Decoracion.valueOf(resultado.getString("decoracion"))
            );
        }

        return new PedidoCajaDulces(
                cliente, estado, fechaEntrega, fechaRegistro, codigo, descripcion,
                resultado.getInt("unidades"),
                Variedad.valueOf(resultado.getString("variedad")),
                Presentacion.valueOf(resultado.getString("presentacion"))
        );
    }

    @Override
    public void insertar(Pedido pedido) {
        String sql = "INSERT INTO pedidos (" +
                "id_cliente, tipo_pedido, estado, fecha_registro, fecha_entrega, descripcion, precio_base, " +
                "porciones, pisos, relleno, decoracion, unidades, variedad, presentacion, codigo" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            asignarParametros(sentencia, pedido);
            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar el pedido.", e);
        }
    }

    @Override
    public void actualizar(Pedido pedido) {
        String sql = "UPDATE pedidos SET " +
                "id_cliente = ?, tipo_pedido = ?, estado = ?, fecha_registro = ?, fecha_entrega = ?, " +
                "descripcion = ?, precio_base = ?, porciones = ?, pisos = ?, relleno = ?, decoracion = ?, " +
                "unidades = ?, variedad = ?, presentacion = ? WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            asignarParametros(sentencia, pedido);
            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el pedido.", e);
        }
    }

    private void asignarParametros(PreparedStatement sentencia, Pedido pedido) throws SQLException {
        sentencia.setInt(1, pedido.getCliente().getId());
        sentencia.setString(3, pedido.getEstado().name());
        sentencia.setDate(4, Date.valueOf(pedido.getFechaRegistro()));
        sentencia.setDate(5, Date.valueOf(pedido.getFechaEntrega()));
        sentencia.setString(6, pedido.getDescripcion());
        sentencia.setDouble(7, pedido.getPrecioBase());

        if (pedido instanceof PedidoTorta torta) {
            sentencia.setString(2, TORTA);
            sentencia.setInt(8, torta.getPorciones());
            sentencia.setInt(9, torta.getPisos());
            sentencia.setString(10, torta.getRelleno().name());
            sentencia.setString(11, torta.getDecoracion().name());
            sentencia.setNull(12, Types.INTEGER);
            sentencia.setNull(13, Types.VARCHAR);
            sentencia.setNull(14, Types.VARCHAR);
        } else if (pedido instanceof PedidoCajaDulces caja) {
            sentencia.setString(2, CAJA_DULCES);
            sentencia.setNull(8, Types.INTEGER);
            sentencia.setNull(9, Types.INTEGER);
            sentencia.setNull(10, Types.VARCHAR);
            sentencia.setNull(11, Types.VARCHAR);
            sentencia.setInt(12, caja.getUnidades());
            sentencia.setString(13, caja.getVariedad().name());
            sentencia.setString(14, caja.getPresentacion().name());
        } else {
            throw new IllegalArgumentException("Tipo de pedido no soportado.");
        }

        sentencia.setString(15, pedido.getCodigo());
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

    @Override
    public int siguienteCorrelativo(LocalDate fecha) {
        String prefijo = "DE-" + fecha.format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(codigo, 13) AS UNSIGNED)), 0) + 1 " +
                "FROM pedidos WHERE codigo LIKE ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, prefijo + "%");

            try (ResultSet resultado = sentencia.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al generar el código del pedido.", e);
        }
    }
}
