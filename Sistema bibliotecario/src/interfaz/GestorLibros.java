package interfaz;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import objetos.Libro;
import objetos.Usuario;

import java.io.*;
import database.conexion;
import java.util.ArrayList;
//clase para guardar y cargar libros
public class GestorLibros {

    private static final String NOMBRE_ARCHIVO = "libros.dat";
    //guardar libros
    public void registrarLibro(Libro libro) throws SQLException {
        String titulo = libro.getTitulo();
        String isbn = libro.getIsbn();
        String autor = libro.getAutor();
        String editorial = libro.getEditorial();
        String edicion = libro.getEdicion();
        String genero = libro.getGenero();
        int anioPublicacion = libro.getAnioPublicacion();
        int numeroEjemplares = libro.getNumeroEjemplares();

        String sql = "INSERT INTO LIBROS (ISBN, TITULO, AUTOR, EDITORIAL, EDICION, GENERO, ANIO_PUBLICACION, NUMERO_EJEMPLARES" +
                 "VALUES (" +
                 "'" + isbn + "', " +
                 "'" + titulo + "', " +
                 "'" + autor + "', " +
                 "'" + editorial + "', " +
                 "'" + edicion + "', " +
                 "'" + genero + "', " +  // La fecha también va como string con comillas
                 "'" + anioPublicacion + "', " +
                 "'" + numeroEjemplares+"')";
        try (
            Connection conn = conexion.getConnection();
            java.sql.Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }

    }
    //cargar libros
    @SuppressWarnings("unchecked")
    public  ArrayList<Libro> cargarLibros() {
        File archivo = new File(NOMBRE_ARCHIVO);
        if (archivo.exists()) {
            try (ObjectInputStream libross = new ObjectInputStream(new FileInputStream(NOMBRE_ARCHIVO))) {
                return (ArrayList<Libro>) libross.readObject();
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
            }
        }
        return new ArrayList<>(); // retorna lista vacía si no hay aarchivo 
    }

    public void eliminar_libro(String TITULO){
         String sql = "DELETE FROM LIBROS WHERE TITULO = " + TITULO;
    try (Connection conn = conexion.getConnection();
        java.sql.Statement stmt = conn.createStatement()) {
        stmt.executeUpdate(sql);
        System.out.println("Libro eliminado con el método inseguro.");

    } catch (SQLException e) {
        System.err.println("Error al eliminar el Libro: " + e.getMessage());
        e.printStackTrace();
    }

    }

    public void modificarLibro(Libro libro) throws SQLException {
    // Obtener todos los datos del objeto libro
        String titulo = libro.getTitulo();
        String isbn = libro.getIsbn();
        String autor = libro.getAutor();
        String editorial = libro.getEditorial();
        String edicion = libro.getEdicion();
        String genero = libro.getGenero();
        int anioPublicacion = libro.getAnioPublicacion();
        int numeroEjemplares = libro.getNumeroEjemplares();

        // Construir la consulta SQL concatenando los valores
        // Nota: Los Strings van con comillas simples (''), los números (int) van sin comillas.
        String sql = "UPDATE LIBROS SET " +
                    "TITULO = '" + titulo + "', " +
                    "AUTOR = '" + autor + "', " +
                    "EDITORIAL = '" + editorial + "', " +
                    "EDICION = '" + edicion + "', " +
                    "GENERO = '" + genero + "', " +
                    "ANIO_PUBLICACION = " + anioPublicacion + ", " +  // Sin comillas
                    "NUMERO_EJEMPLARES = " + numeroEjemplares + " " + // Sin comillas
                    "WHERE ISBN = '" + isbn + "'";

        // Usar un Statement simple en lugar de PreparedStatement
        try (Connection conn = conexion.getConnection();
            java.sql.Statement stmt = conn.createStatement()) {

            int filasActualizadas = stmt.executeUpdate(sql);
            
            if (filasActualizadas > 0) {
                System.out.println("Libro actualizado exitosamente (método inseguro).");
            } else {
                System.out.println("No se encontró ningún libro con el ISBN: " + isbn);
            }

        } catch (SQLException e) {
            System.err.println("Error al modificar el libro (método inseguro): " + e.getMessage());
            e.printStackTrace();
            throw e; // Re-lanzar la excepción
        }
    }

    public Libro traerlibro(String isbn){
        String sql = "SELECT * FROM LIBROS WHERE ISBN = '"+ isbn+"'";
        Libro libroamodificar = null;
        try (Connection conn = conexion.getConnection();
         java.sql.Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) { 

        
        if (rs.next()) {
             libroamodificar = new Libro(
                    isbn,
                    rs.getString("TITULO"),
                    rs.getString("AUTOR"),
                    rs.getString("EDITORIAL"),
                    rs.getString("EDICION"),
                    rs.getString("GENERO"),
                    rs.getInt("ANIO_PUBLICACION"),
                    rs.getInt("NUMERO_EJEMPLARES")
                   
                );
              
        }
        

    } catch (SQLException e) {
        System.err.println("Error al generar el siguiente ID: " + e.getMessage());
        e.printStackTrace();
    }
        return libroamodificar;
    }

    public void actualizar_ejemplares(String isbn ,String masmenos) throws SQLException{
        
        String sql="UPDATE LIBROS SET NUMERO_EJEMPLARES = NUMERO_EJEMPLARES "+ masmenos +" 1 WHERE ISBN = '"+isbn+"'";
        try (Connection conn = conexion.getConnection();
         java.sql.Statement stmt = conn.createStatement()) {
            
            // 5. Ejecutar el string de SQL (aquí es donde ocurre el ataque)
            stmt.executeUpdate(sql);
        }
        catch (SQLException e) {
        System.err.println("Error al aactualizar : " + e.getMessage());
        e.printStackTrace();
        }

    }




}