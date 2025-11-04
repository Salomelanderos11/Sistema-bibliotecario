package objetos;

import java.io.Serializable;
import java.time.LocalDate;
// clase de objeto prestamo
public class Prestamo implements Serializable {

    private String idPrestamo;
    private String isbnLibro;
    private int idUsuario; 
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucion;
    private boolean devuelto;

    // constructor
    public Prestamo(String idPrestamo, String isbnLibro, int idUsuario, LocalDate fechaPrestamo, LocalDate fechaDevolucion, boolean devuelto) {
        this.idPrestamo = idPrestamo;
        this.isbnLibro = isbnLibro;
        this.idUsuario = idUsuario;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucion = fechaDevolucion;
        this.devuelto = false;
    }

    // seters y getters
    public String getIdPrestamo() { return idPrestamo; }
    public String getIsbnLibro() { return isbnLibro; }
    public int getIdUsuario() { return idUsuario; } 
    public LocalDate getFechaPrestamo() { return fechaPrestamo; }
    public LocalDate getFechaDevolucion() { return fechaDevolucion; }
    public void setFechaDevolucion(LocalDate fechaDevolucion) { this.fechaDevolucion = fechaDevolucion; }
    public boolean getDevuelto() { return devuelto; }
    public void setDevuelto(boolean devuelto) { this.devuelto = devuelto; }
}