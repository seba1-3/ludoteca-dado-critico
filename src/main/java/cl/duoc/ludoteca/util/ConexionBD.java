package cl.duoc.ludoteca.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Centraliza los parámetros de conexión. CAMBIA USUARIO y CLAVE por los de tu MySQL. */
public final class ConexionBD {
    private static final String URL =
            "jdbc:mysql://localhost:3306/ludoteca?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8";
    private static final String USUARIO = "root";
    private static final String CLAVE = "Segachme135907.";

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
