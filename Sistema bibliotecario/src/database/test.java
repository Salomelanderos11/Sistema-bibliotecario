package database;
import java.sql.SQLException;

import javax.swing.JFrame;

import interfaz.GestorUsuarios;
import java.sql.Connection;
import interfaz.*;
import objetos.*;
public class test {

    public static void main(String[] args) {
        
        
        System.out.println("Intentando conectar a la base de datos...");

        try (Connection conn = conexion.getConnection()) {

            // Si la conexión (conn) no es nula y es válida, funcionó.
            if (conn != null && conn.isValid(5)) {
                System.out.println("-------------------------------------");
                System.out.println("¡CONEXIÓN EXITOSA!");
                System.out.println("Conectado a: " + conn.getCatalog());
                System.out.println("-------------------------------------");

                // Aquí puedes probar los métodos de GestorUsuarios
                GestorLibros gestor = new GestorLibros();
                Libro libro = new Libro("978849", "EL CODIGO DA VINCI", "DAN BROWN", "PLANETA", "TAPA DURA", "SUSPENSO", 2,2);
                gestor.registrarLibro(libro);
                
            }
            
        } catch (Exception e) {
            // Si algo falla, se imprimirá el error aquí
            System.err.println("-------------------------------------");
            System.err.println("FALLO LA CONEXIÓN:");
            System.err.println("Mensaje: " + e.getMessage());
            System.err.println("-------------------------------------");
            e.printStackTrace();
        }
    }
}
