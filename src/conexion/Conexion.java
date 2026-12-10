package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Crea las conexiones JDBC a la base de datos sistema_bancario.
 * Cada llamada devuelve una conexion nueva, asi cada hilo u operacion
 * trabaja con su propia conexion.
 */
public class Conexion {

    private static final String URL = "jdbc:mariadb://localhost:3306/sistema_bancario?sslMode=disable";
    private static final String USUARIO = "usuario_banco";
    private static final String CLAVE = "Banco2026";

    private Conexion() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
