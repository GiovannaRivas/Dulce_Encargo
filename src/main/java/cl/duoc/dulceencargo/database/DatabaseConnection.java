package cl.duoc.dulceencargo.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/dulce_encargo";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void cerrarConexion(Connection con) {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException e) {
                System.out.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }

    public static boolean probarConexion() {
        Connection con = null;
        try {
            con = getConnection();
            return true;
        } catch (SQLException e) {
            return false;
        } finally {
            cerrarConexion(con);
        }
    }
}
