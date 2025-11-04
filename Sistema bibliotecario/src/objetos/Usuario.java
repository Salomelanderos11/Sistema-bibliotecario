package objetos;

import java.io.Serializable;
import java.time.LocalDate;

// clase de objeto usuario que hereda de persona
public class Usuario extends Persona implements Serializable {

    private int id;
    private String username;
    private String correoElectronico;
    private String contrasena;

    public Usuario(
            //parametros de persona
            String nombre, String apellidoPaterno, String apellidoMaterno,
            LocalDate fechaNacimiento, String domicilio, String genero,
            String celular, String curp,
            // parámetros propios de usuario
            int id, String username, String correoElectronico, String contrasena) {

        super(nombre, apellidoPaterno, apellidoMaterno, fechaNacimiento, domicilio,
              genero, celular, curp);

        this.id = id;
        this.username = username;
        this.correoElectronico = correoElectronico;
        this.contrasena = contrasena;
    }

    // seters y getters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public void setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    // retornar un string con los datos del usuario
    public String toString() {
        return "Usuario{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", correoElectronico='" + correoElectronico + '\'' +
                ", datosPersonales=" + super.toString() +
                '}';
    }
}