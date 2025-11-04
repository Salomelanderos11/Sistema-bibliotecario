// Archivo: interfaz/GestorPrestamos.java
package interfaz;

import objetos.Prestamo;
import objetos.Usuario;

import java.io.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;

import database.conexion;
// clase para guardar y cargar prestamos
public class GestorPrestamos {
    private static final String NOMBRE_ARCHIVO = "prestamos.dat";
    // guardar prestamos
    public static void guardarPrestamos(ArrayList<Prestamo> listaPrestamos) {
        try (ObjectOutputStream prestas = new ObjectOutputStream(new FileOutputStream(NOMBRE_ARCHIVO))) {
            prestas.writeObject(listaPrestamos);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public ArrayList<Prestamo> cargarprestamos() throws SQLException {
        ArrayList<Prestamo> listaprestamos = new ArrayList<>();
        String sql = "SELECT * FROM USUARIOS";
        try (
            Connection conn = conexion.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {  //usar para select

            while (rs.next()) { // mientras existan filas
                Prestamo prestamo = new Prestamo(
                    rs.getString("ID_PRESTAMO"),
                    rs.getString("ISBN_LIBRO"),
                    rs.getInt("ID_USUARIO"),
                    rs.getDate("FECHA_PRESTAMO").toLocalDate(),
                    rs.getDate("FECHA_DEVOLUCION").toLocalDate(),
                    rs.getBoolean("DEVUELTO")
                    
                );
                listaprestamos.add(prestamo);
            }
        }
        return listaprestamos;
    }

    
    public void registrarPrestamo(Prestamo prestamo) throws SQLException {
        
        // 1. Obtener todos los datos en strings
        String isbn = prestamo.getIsbnLibro();
        int idusuario = prestamo.getIdUsuario();
        String fecha = prestamo.getFechaPrestamo().toString();//Formatear la fecha a un string que SQL entienda (YYYY-MM-DD)
        String fechadev = prestamo.getFechaDevolucion().toString();
        boolean devuelto = prestamo.getDevuelto();
        
        // 2. Formatear la fecha a un string que SQL entienda (YYYY-MM-DD)
        // Nota: Esto fallará si la fecha es nula.

        // 3. Construir (concatenar) el string de SQL manualmente
        // Nota cómo hay que rodear cada valor de string con comillas simples ' '
        String sql = "INSERT INTO PRESTAMOS (ISBN_LIBRO, ID_USUARIO,FECHA_PRESTAMO, FECHA_DEVOLUCION, DEVUELTO, ) " +
                    "VALUES (" +
                    "'" + isbn + "', " +
                    "'" + idusuario + "', " +
                    "'" + fecha + "', " +
                    "'" + fechadev + "', " +
                    "'" + devuelto+ 
                    ")"; // Cierra el VALUES
        
        // 4. Se usa un Statement simple, no un PreparedStatement
        try (Connection conn = conexion.getConnection();
            java.sql.Statement stmt = conn.createStatement()) {
            
            // 5. Ejecutar el string de SQL (aquí es donde ocurre el ataque)
            stmt.executeUpdate(sql);
        }
    }

    public void eliminarprestamo(String idpres) throws SQLException {
        
        String sql = "DELETE FROM PRESTAMOS WHERE ID_PRESTAMO = " + idpres;
        try (Connection conn = conexion.getConnection();
            java.sql.Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
            System.out.println("PRESTAMO eliminado con el método inseguro.");

        } catch (SQLException e) {
            System.err.println("Error al eliminar el usuario: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public Prestamo traerPrestamo(String idpres) throws SQLException {
        Prestamo prestamo = null;
        String sql = "SELECT * FROM PRESTAMOS WHERE ID_PRESTAMO = "+idpres;
        try (
            Connection conn = conexion.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {  //usar para select

            while (rs.next()) { // mientras existan filas
                    prestamo = new Prestamo(
                    rs.getString("ID_PRESTAMO"),
                    rs.getString("ISBN_LIBRO"),
                    rs.getInt("ID_USUARIO"),
                    rs.getDate("FECHA_PRESTAMO").toLocalDate(),
                    rs.getDate("FECHA_DEVOLUCION").toLocalDate(),
                    rs.getBoolean("DEVUELTO")
                    
                );
                
            }
        }
        return prestamo;
    }

    public boolean  modificarfecha(String idpres, String nuevafech) throws SQLException {
        
        String sql = "UPDATE PRESTAMOS SET FECHA_DEVOLUCION = '"+nuevafech +"' WHERE ID_PRESTAMO ="+ idpres;
        try (Connection conn = conexion.getConnection();
            java.sql.Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
            System.out.println("PRESTAMO ACTUALIZADO.");
            return true;
        } catch (SQLException e) {
            System.err.println("Error al ACTUALIZAR el PRESTAMO: " + e.getMessage());
            e.printStackTrace();
            return false;
        }

    }
    public boolean  marcarDevuelto(String idpres ) throws SQLException {
        
        String sql = "UPDATE PRESTAMOS SET DEVUELTO = 'TRUE' WHERE ID_PRESTAMO ="+ idpres;
        try (Connection conn = conexion.getConnection();
            java.sql.Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
            System.out.println("El libro ha sido devuelto.");
            return true;
        } catch (SQLException e) {
            System.err.println("Error al ACTUALIZAR el PRESTAMO: " + e.getMessage());
            e.printStackTrace();
            return false;
        }

    }

}
