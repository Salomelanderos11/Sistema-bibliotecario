package interfaz;

import objetos.Libro;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.util.ArrayList;

// Panel para registrar y modificar libros
public class RegistroLibroPanel extends JPanel {

    
    private JTextField txtIsbn, txtTitulo, txtAutor, txtEditorial, txtAnio, txtEjemplares, txtEdicion, txtGenero;
    private JButton btnRegistrarLibro;

    //  Variables de estado y de Fondo
    private Libro libroParaModificar = null;
    private Inicio framePrincipal;
    private Image imagenFondo;

    private GestorLibros GestorLibros = new GestorLibros();
    //constructor del panel
    public RegistroLibroPanel(Inicio framePrincipal) {
        this.framePrincipal = framePrincipal;

        // Cargar la imagen de fondo
        try {
            this.imagenFondo = new ImageIcon("src/imgs/fondolibros.png").getImage();
        } catch (Exception e) {
            System.err.println("No se pudo cargar la imagen de fondo para el formulario de libro.");
            this.imagenFondo = null;
        }

        //  Configuración del panel principal
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        //  titulo principal
        JLabel lblTituloPrincipal = new JLabel("Gestión de Libros");
        lblTituloPrincipal.setFont(new Font("Calibri", Font.BOLD, 28));
        lblTituloPrincipal.setForeground(Color.WHITE); // Texto blanco para contraste
        lblTituloPrincipal.setHorizontalAlignment(SwingConstants.CENTER);
        lblTituloPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        add(lblTituloPrincipal, BorderLayout.NORTH);

        // panel del formulario 
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setOpaque(false); // Hacer transparente para que se vea el fondo
        GridBagConstraints gbc = new GridBagConstraints();
        
        // style para el formulario
        Font fuenteGeneral = new Font("Comic Sans MS", Font.BOLD, 16);
        Font fuenteTitulo = new Font("Sans Serif", Font.BOLD, 24);
        Color colorCampo = new Color(215, 205, 200);
        Border bordeCampo = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 160, 130)),
            BorderFactory.createEmptyBorder(2, 5, 2, 5));
        
        // Subtitulo del formulario
        JLabel lblSubtitulo = new JLabel("Formulario de Registro y Edición");
        lblSubtitulo.setFont(fuenteTitulo);
        lblSubtitulo.setForeground(Color.white);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 30, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        panelFormulario.add(lblSubtitulo, gbc);

        gbc.gridwidth = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 5, 10); gbc.weightx = 1.0;

        //  Campos del formulario 
        txtIsbn = agregarCampo("ISBN:", 1, fuenteGeneral, colorCampo, bordeCampo, gbc, panelFormulario);
        txtIsbn.setForeground(Color.DARK_GRAY);
        txtTitulo = agregarCampo("Título:", 2, fuenteGeneral, colorCampo, bordeCampo, gbc, panelFormulario);
        txtTitulo.setForeground(Color.DARK_GRAY); 
        txtAutor = agregarCampo("Autor:", 3, fuenteGeneral, colorCampo, bordeCampo, gbc, panelFormulario);
        txtAutor.setForeground(Color.DARK_GRAY);
        txtEditorial = agregarCampo("Editorial:", 4, fuenteGeneral, colorCampo, bordeCampo, gbc, panelFormulario);
        txtEditorial.setForeground(Color.DARK_GRAY); 
        txtEdicion = agregarCampo("Edición:", 5, fuenteGeneral, colorCampo, bordeCampo, gbc, panelFormulario);
        txtEdicion.setForeground(Color.DARK_GRAY);
        txtGenero = agregarCampo("Género:", 6, fuenteGeneral, colorCampo, bordeCampo, gbc, panelFormulario);
        txtGenero.setForeground(Color.DARK_GRAY);
        txtAnio = agregarCampo("Año de Publicación:", 7, fuenteGeneral, colorCampo, bordeCampo, gbc, panelFormulario);
        txtAnio.setForeground(Color.DARK_GRAY);
        txtEjemplares = agregarCampo("Número de Ejemplares:", 8, fuenteGeneral, colorCampo, bordeCampo, gbc, panelFormulario);
        txtEjemplares.setForeground(Color.DARK_GRAY);

        //  boton registro
        btnRegistrarLibro = new JButton("Registrar Libro");
        btnRegistrarLibro.setFont(fuenteGeneral);
        gbc.gridx = 1; gbc.gridy = 9; gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(20, 10, 10, 10);
        panelFormulario.add(btnRegistrarLibro, gbc);
        
        add(panelFormulario, BorderLayout.CENTER);

        //  panel y boton de volver al inicio
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelSur.setOpaque(false);
        JButton btnInicio = new JButton("<< Volver a Inicio");
        btnInicio.setFont(new Font("Calibri", Font.BOLD, 14));
        btnInicio.addActionListener(e -> framePrincipal.mostrarPanel("BIENVENIDA"));
        panelSur.add(btnInicio);
        add(panelSur, BorderLayout.SOUTH);
        
        btnRegistrarLibro.addActionListener(e -> registrarLibro());
    }

    //dibuja la imagen de fondo
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (imagenFondo != null) {
            g.drawImage(imagenFondo, 0, 0, getWidth(), getHeight(), this);
        }
    }
    //cargar datos del libro a modificar
    public void cargarDatosLibro(Libro libro) {
        this.libroParaModificar = libro;
        txtIsbn.setText(libro.getIsbn());
        txtIsbn.setEditable(false);
        txtTitulo.setText(libro.getTitulo());
        txtAutor.setText(libro.getAutor());
        txtEditorial.setText(libro.getEditorial());
        txtEdicion.setText(libro.getEdicion());
        txtGenero.setText(libro.getGenero());
        txtAnio.setText(String.valueOf(libro.getAnioPublicacion()));
        txtEjemplares.setText(String.valueOf(libro.getNumeroEjemplares()));
        btnRegistrarLibro.setText("Guardar Cambios");
    }

    private JTextField agregarCampo(String textoLabel, int y, Font f, Color c, Border b, GridBagConstraints gbc, JPanel panel) {
        JLabel label = new JLabel(textoLabel);
        label.setFont(f);
        label.setForeground(Color.white); // Texto oscuro
        gbc.gridx = 0; gbc.gridy = y; gbc.anchor = GridBagConstraints.EAST; gbc.weightx = 0.0;
        panel.add(label, gbc);

        JTextField textField = new JTextField(20);
        textField.setFont(f);
        textField.setBackground(c);
        textField.setBorder(b);
        gbc.gridx = 1; gbc.gridy = y; gbc.anchor = GridBagConstraints.WEST; gbc.weightx = 1.0;
        panel.add(textField, gbc);
        return textField;
    }
    //metodo para registrar libro
    private void registrarLibro() {
        try {
            String isbn = txtIsbn.getText().trim();
            String titulo = txtTitulo.getText().trim();
            String autor = txtAutor.getText().trim();
            String editorial = txtEditorial.getText().trim();
            String edicion = txtEdicion.getText().trim();
            String genero = txtGenero.getText().trim();
            int anio = Integer.parseInt(txtAnio.getText().trim());
            int ejemplares = Integer.parseInt(txtEjemplares.getText().trim());
            
            if(isbn.isEmpty() || titulo.isEmpty() || autor.isEmpty()) {
                JOptionPane.showMessageDialog(this, "ISBN, Título y Autor son obligatorios.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

           // ArrayList<Libro> listaLibros = GestorLibros.cargarLibros();
            
            if (libroParaModificar != null) {
                
                GestorLibros.modificarLibro(libroParaModificar);
            } else {
                if (GestorLibros.traerlibro(isbn) != null) {
                    JOptionPane.showMessageDialog(this, "El ISBN '" + isbn + "' ya existe.", "Error de Duplicado", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            Libro libro = new Libro(isbn, titulo, autor, editorial, edicion, genero, anio, ejemplares);
           // listaLibros.add(libro);
            GestorLibros.registrarLibro(libro);

            JOptionPane.showMessageDialog(this, "Libro guardado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarCampos();
            framePrincipal.mostrarPanel("BIENVENIDA");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El año y el número de ejemplares deben ser números válidos.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ocurrió un error al guardar el libro: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    //limpiar campos del formulario
    private void limpiarCampos() {
        txtIsbn.setText("");
        txtTitulo.setText("");
        txtAutor.setText("");
        txtEditorial.setText("");
        txtEdicion.setText("");
        txtGenero.setText("");
        txtAnio.setText("");
        txtEjemplares.setText("");
        
        txtIsbn.setEditable(true);
        btnRegistrarLibro.setText("Registrar Libro");
        this.libroParaModificar = null;
    }
}