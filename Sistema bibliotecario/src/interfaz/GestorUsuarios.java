package interfaz; // O el paquete donde esté

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date; // ¡Importante! Usa java.sql.Date
import java.util.ArrayList;

import database.conexion;
import objetos.Usuario;

public class GestorUsuarios {

    /**
     * Carga todos los usuarios de la base de datos.
     */
    public ArrayList<Usuario> cargarUsuarios() throws SQLException {
        ArrayList<Usuario> listaUsuarios = new ArrayList<>();
        String sql = "SELECT * FROM USUARIOS";

        try (
            Connection conn = conexion.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {  //usar para select

            while (rs.next()) { // mientras existan filas
                Usuario usuario = new Usuario(
                    rs.getString("NOMBRE"),
                    rs.getString("APELLIDO_PATERNO"),
                    rs.getString("APELLIDO_MATERNO"),
                    rs.getDate("FECHA_NACIMIENTO").toLocalDate(),
                    rs.getString("DOMICILIO"),
                    rs.getString("GENERO"),
                    rs.getString("CELULAR"),
                    rs.getString("CURP"),
                    rs.getInt("ID_USUARIO"), // Atributos de Usuario
                    rs.getString("USERNAME"),
                    rs.getString("CORREO_ELECTRONICO"),
                    rs.getString("CONTRASENA")
                );
                listaUsuarios.add(usuario);
            }
        }
        return listaUsuarios;
    }

    
public void registrarUsuario(Usuario usuario) throws SQLException {
    
    // 1. Obtener todos los datos en strings
    String username = usuario.getUsername();
    String contrasena = usuario.getContrasena();
    String nombre = usuario.getNombre();
    String ap = usuario.getApellidoPaterno();
    String am = usuario.getApellidoMaterno();
    
    // 2. Formatear la fecha a un string que SQL entienda (YYYY-MM-DD)
    // Nota: Esto fallará si la fecha es nula.
    String fechaNac = usuario.getFechaNacimiento().toString(); 
    
    String domicilio = usuario.getDomicilio();
    String genero = usuario.getGenero();
    String celular = usuario.getCelular();
    String curp = usuario.getCurp();
    String correo = usuario.getCorreoElectronico();

    // 3. Construir (concatenar) el string de SQL manualmente
    // Nota cómo hay que rodear cada valor de string con comillas simples ' '
    String sql = "INSERT INTO USUARIOS (USERNAME, CONTRASENA, NOMBRE, APELLIDO_PATERNO, APELLIDO_MATERNO, " +
                 "FECHA_NACIMIENTO, DOMICILIO, GENERO, CELULAR, CURP, CORREO_ELECTRONICO) " +
                 "VALUES (" +
                 "'" + username + "', " +
                 "'" + contrasena + "', " +
                 "'" + nombre + "', " +
                 "'" + ap + "', " +
                 "'" + am + "', " +
                 "'" + fechaNac + "', " +  // La fecha también va como string con comillas
                 "'" + domicilio + "', " +
                 "'" + genero + "', " +
                 "'" + celular + "', " +
                 "'" + curp + "', " +
                 "'" + correo + "'" +
                 ")"; // Cierra el VALUES
    
    // 4. Se usa un Statement simple, no un PreparedStatement
    try (Connection conn = conexion.getConnection();
         java.sql.Statement stmt = conn.createStatement()) {
        
        // 5. Ejecutar el string de SQL (aquí es donde ocurre el ataque)
        stmt.executeUpdate(sql);
    }
}

public void eliminarsuario(int idUsuario) throws SQLException {
    
    String sql = "DELETE FROM USUARIOS WHERE ID_USUARIO = " + idUsuario;
    try (Connection conn = conexion.getConnection();
        java.sql.Statement stmt = conn.createStatement()) {
        stmt.executeUpdate(sql);
        System.out.println("Usuario eliminado con el método inseguro.");

    } catch (SQLException e) {
        System.err.println("Error al eliminar el usuario: " + e.getMessage());
        e.printStackTrace();
    }
}

    

public Usuario traerUsuario(int id){
    String sql = "SELECT * FROM USUARIOS WHERE ID_USUARIO = " + id;
    Usuario usuario = null;
    try (Connection conn = conexion.getConnection();
         java.sql.Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) { 

        
        if (rs.next()) {
             usuario = new Usuario(
                    rs.getString("NOMBRE"),
                    rs.getString("APELLIDO_PATERNO"),
                    rs.getString("APELLIDO_MATERNO"),
                    rs.getDate("FECHA_NACIMIENTO").toLocalDate(),
                    rs.getString("DOMICILIO"),
                    rs.getString("GENERO"),
                    rs.getString("CELULAR"),
                    rs.getString("CURP"),
                    rs.getInt("ID_USUARIO"), 
                    rs.getString("USERNAME"),
                    rs.getString("CORREO_ELECTRONICO"),
                    rs.getString("CONTRASENA")
                );
              
        }
        

    } catch (SQLException e) {
        System.err.println("Error al generar el siguiente ID: " + e.getMessage());
        e.printStackTrace();
    }
    return usuario;  
    
}

public void actualizarusuario(Usuario nuevoDatos) throws SQLException {
    String sql = "UPDATE USUARIOS SET " + "USERNAME = '" + nuevoDatos.getUsername() + "', " +
                 "CONTRASENA = '" + nuevoDatos.getContrasena() + "', " +
                 "NOMBRE = '" + nuevoDatos.getNombre() + "', " +
                 "APELLIDO_PATERNO = '" + nuevoDatos.getApellidoPaterno() + "', " +
                 "APELLIDO_MATERNO = '" + nuevoDatos.getApellidoMaterno() + "', " +
                 "FECHA_NACIMIENTO = '" + nuevoDatos.getFechaNacimiento().toString() + "', " +
                 "DOMICILIO = '" + nuevoDatos.getDomicilio() + "', " +
                 "GENERO = '" + nuevoDatos.getGenero() + "', " +
                 "CELULAR = '" + nuevoDatos.getCelular() + "', " +
                 "CURP = '" + nuevoDatos.getCurp() + "', " +
                 "CORREO_ELECTRONICO = '" + nuevoDatos.getCorreoElectronico() + "' " +
                 "WHERE ID_USUARIO = " + nuevoDatos.getId();
    try (Connection conn = conexion.getConnection();
        java.sql.Statement stmt = conn.createStatement()) {
        stmt.executeUpdate(sql);
        System.out.println("Usuario actualizado.");

    } catch (SQLException e) {
        System.err.println("Error al eliminar el usuario: " + e.getMessage());
        e.printStackTrace();
    }
}
    public int generarSiguienteId (){
        int id = 1;
        String sql = "SELECT TOP 1 ID_USUARIO FROM USUARIOS ORDER BY ID_USUARIO DESC";
        try (Connection conn = conexion.getConnection();
         java.sql.Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) { // <-- 1. Usa executeQuery

        // 2. Verifica si la consulta devolvió un resultado
        if (rs.next()) {
            // 3. Obtiene el valor de la columna
            int idMaximo = rs.getInt("ID_USUARIO"); 
            
            // 4. Calcula el siguiente ID
            id = idMaximo + 1;
        }
        // Si rs.next() es falso, la tabla está vacía, e idSiguiente se queda en 1

    } catch (SQLException e) {
        System.err.println("Error al generar el siguiente ID: " + e.getMessage());
        e.printStackTrace();
    }
    
    return id;
    }

}