
package cl.dulceencanto;

import cl.dulceencanto.database.ConexionBD;
import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexionBD {

    public static void main(String[] args) {

        try (Connection conexion = ConexionBD.getConnection()) {

            System.out.println("¡Conexión exitosa con MySQL!");
            System.out.println("Base de datos: " +
                    conexion.getCatalog());

        } catch (SQLException e) {
            System.out.println("Error al conectar con MySQL:");
            e.printStackTrace();
        }
    }
}