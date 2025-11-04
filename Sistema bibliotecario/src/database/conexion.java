package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class conexion {

    // --- CONFIGURA ESTOS 4 VALORES ---
    private static final String HOST = "localhost"; // Ej: "localhost" o "MI-PC\\SQLEXPRESS"
    private static final String BASE_DE_DATOS = "BIBLIOTECA"; // O el nombre de tu BD
    private static final String USUARIO = "SALOME"; // Ej: "sa"
    private static final String CONTRASENA = "Lansal11";
    // ---------------------------------
    /*CREATE LOGIN SALOME WITH PASSWORD = 'Lansal11';
GO
ALTER SERVER ROLE sysadmin ADD MEMBER SALOME;
GO
EXIT;
GO
*/
    // Cadena de conexión para SQL Server con el driver moderno
    // NOTA: 'encrypt=true' y 'trustServerCertificate=true' son necesarios
    // para evitar errores de SSL con los drivers JDBC actuales.
    private static final String URL = 
        String.format("jdbc:sqlserver://%s:1433;databaseName=%s;encrypt=true;trustServerCertificate=true;",
                      HOST, BASE_DE_DATOS);

    /**
     * Obtiene una conexión activa a la base de datos.
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Esto registra el driver que acabas de agregar
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("Error: No se encontró el driver JDBC de SQL Server.");
            e.printStackTrace();
            throw new SQLException("Driver no encontrado", e);
        }
        
        // Intenta conectar y devuelve la conexión
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }
}