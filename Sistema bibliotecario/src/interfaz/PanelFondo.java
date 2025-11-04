
package interfaz;

import java.awt.*;
import javax.swing.*;

// Panel que contiene la imagen principal de fondo
public class PanelFondo extends JPanel {

    private Image imagenFondo;

    public PanelFondo(String rutaImagen) {
        try {
            this.imagenFondo = new ImageIcon(rutaImagen).getImage();
        } catch (Exception e) {
            System.err.println("No se pudo cargar la imagen de fondo: " + rutaImagen);
            this.imagenFondo = null;
        }
    }
    //dibuja la imagen de fondo
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (imagenFondo != null) {
            
            g.drawImage(imagenFondo, 0, 0, getWidth(), getHeight(), this);
        }
    }
}