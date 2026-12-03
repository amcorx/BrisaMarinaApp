package cl.duoc.brisamarina.conexion;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {
    public static void main(String[] args) {
        try (Connection con = ConexionBD.getConnection()) {
            System.out.println("Conexión OK: " + con.getMetaData().getDatabaseProductName());
        } catch (SQLException e) {
            System.out.println("No conecta: " + e.getMessage());
        }
    }
}
