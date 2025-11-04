package interfaz;

import objetos.Usuario;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

// Panel para registrar y modificar usuarios
public class RegistroUsuarioPanel extends JPanel {

    // componentes
    private JTextField txtNombre, txtApellidoPaterno, txtApellidoMaterno, txtFechaNacimiento,
                     txtDomicilio, txtCelular, txtCurp, txtUsername, txtCorreo, txtId;
    private JComboBox<String> comboGenero;
    private JPasswordField txtContrasena;
    private JButton btnRegistrar;

    // Variables de estado y de fondo
    private Usuario usuarioParaModificar = null;
    private Inicio framePrincipal;
    private Image imagenFondo;

    private GestorUsuarios gestorUsuarios = new GestorUsuarios();

    public RegistroUsuarioPanel(Inicio framePrincipal) {
        this.framePrincipal = framePrincipal;

        // crgar la imagen de fondo
        try {
            this.imagenFondo = new ImageIcon("src/imgs/fondousuarios.png").getImage();
        } catch (Exception e) {
            System.err.println("No se pudo cargar la imagen de fondo para el formulario de usuario.");
            this.imagenFondo = null;
        }

        // layout y borde del panel principal
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // titulo principal
        JLabel lblTituloPrincipal = new JLabel("Gestión de Usuarios");
        lblTituloPrincipal.setFont(new Font("Calibri", Font.BOLD, 32));
        lblTituloPrincipal.setForeground(Color.WHITE); // Texto blanco para mejor contraste
        lblTituloPrincipal.setHorizontalAlignment(SwingConstants.CENTER);
        lblTituloPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        add(lblTituloPrincipal, BorderLayout.NORTH);

        // panel del formulario
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setOpaque(false); // Hacer transparente para que se vea el fondo
        GridBagConstraints gbc = new GridBagConstraints();

        // style para el formulario
        Font fuenteGeneral = new Font("Comic Sans MS", Font.BOLD, 16);
        Font fuenteTitulo = new Font("Sans Serif", Font.BOLD, 28);
        Color colorCampo = new Color(245, 235, 220);
        Border bordeCampo = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 160, 130)),
            BorderFactory.createEmptyBorder(2, 5, 2, 5)
        );

        // Subtitulo del formulario
        JLabel lblSubtitulo = new JLabel("Formulario de Registro y Edición");
        lblSubtitulo.setFont(fuenteTitulo);
        lblSubtitulo.setForeground(new Color(25, 25, 25)); // Texto oscuro
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 4;
        gbc.insets = new Insets(0, 0, 30, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        panelFormulario.add(lblSubtitulo, gbc);

        gbc.gridwidth = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 5, 10);

        // campos del formulario
        agregarComponente(new JLabel("ID Usuario (autogenerado):"), 0, 1, fuenteGeneral, gbc, panelFormulario);
        txtId = crearTextField(fuenteGeneral, colorCampo, bordeCampo);
        txtId.setEditable(false);
        txtId.setBackground(new Color(225, 225, 225));
        agregarComponente(txtId, 1, 1, gbc, panelFormulario);
        
        agregarComponente(new JLabel("Nombre:"), 2, 1, fuenteGeneral, gbc, panelFormulario);
        txtNombre = crearTextField(fuenteGeneral, colorCampo, bordeCampo);
        agregarComponente(txtNombre, 3, 1, gbc, panelFormulario);
        
        agregarComponente(new JLabel("Apellido Paterno:"), 0, 2, fuenteGeneral, gbc, panelFormulario);
        txtApellidoPaterno = crearTextField(fuenteGeneral, colorCampo, bordeCampo);
        agregarComponente(txtApellidoPaterno, 1, 2, gbc, panelFormulario);
        
        agregarComponente(new JLabel("Apellido Materno:"), 2, 2, fuenteGeneral, gbc, panelFormulario);
        txtApellidoMaterno = crearTextField(fuenteGeneral, colorCampo, bordeCampo);
        agregarComponente(txtApellidoMaterno, 3, 2, gbc, panelFormulario);

        agregarComponente(new JLabel("Fecha Nacimiento (YYYY-MM-DD):"), 0, 3, fuenteGeneral, gbc, panelFormulario);
        txtFechaNacimiento = crearTextField(fuenteGeneral, colorCampo, bordeCampo);
        agregarComponente(txtFechaNacimiento, 1, 3, gbc, panelFormulario);
        
        agregarComponente(new JLabel("Domicilio:"), 2, 3, fuenteGeneral, gbc, panelFormulario);
        txtDomicilio = crearTextField(fuenteGeneral, colorCampo, bordeCampo);
        agregarComponente(txtDomicilio, 3, 3, gbc, panelFormulario);

        agregarComponente(new JLabel("Género:"), 0, 4, fuenteGeneral, gbc, panelFormulario);
        comboGenero = new JComboBox<>(new String[]{"No especificado", "Masculino", "Femenino"});
        comboGenero.setFont(fuenteGeneral);
        comboGenero.setBackground(colorCampo);
        agregarComponente(comboGenero, 1, 4, gbc, panelFormulario);

        agregarComponente(new JLabel("Celular:"), 2, 4, fuenteGeneral, gbc, panelFormulario);
        txtCelular = crearTextField(fuenteGeneral, colorCampo, bordeCampo);
        agregarComponente(txtCelular, 3, 4, gbc, panelFormulario);

        agregarComponente(new JLabel("CURP:"), 0, 5, fuenteGeneral, gbc, panelFormulario);
        txtCurp = crearTextField(fuenteGeneral, colorCampo, bordeCampo);
        agregarComponente(txtCurp, 1, 5, gbc, panelFormulario);
        
        agregarComponente(new JLabel("Username:"), 2, 5, fuenteGeneral, gbc, panelFormulario);
        txtUsername = crearTextField(fuenteGeneral, colorCampo, bordeCampo);
        agregarComponente(txtUsername, 3, 5, gbc, panelFormulario);

        agregarComponente(new JLabel("Correo Electrónico:"), 0, 6, fuenteGeneral, gbc, panelFormulario);
        txtCorreo = crearTextField(fuenteGeneral, colorCampo, bordeCampo);
        agregarComponente(txtCorreo, 1, 6, gbc, panelFormulario);

        agregarComponente(new JLabel("Contraseña:"), 2, 6, fuenteGeneral, gbc, panelFormulario);
        txtContrasena = new JPasswordField();
        txtContrasena.setFont(fuenteGeneral);
        txtContrasena.setBackground(colorCampo);
        txtContrasena.setBorder(bordeCampo);
        agregarComponente(txtContrasena, 3, 6, gbc, panelFormulario);
        //  boton registro
        btnRegistrar = new JButton("Registrar");
        btnRegistrar.setFont(fuenteGeneral);
        gbc.gridx = 3; gbc.gridy = 7; gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(20, 10, 10, 10);
        panelFormulario.add(btnRegistrar, gbc);
        
        add(panelFormulario, BorderLayout.CENTER);

        //  panel y boton de volver al inicio
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelSur.setOpaque(false);
        JButton btnInicio = new JButton("<< Volver a Inicio");
        btnInicio.setFont(new Font("Calibri", Font.BOLD, 14));
        btnInicio.addActionListener(e -> framePrincipal.mostrarPanel("BIENVENIDA"));
        panelSur.add(btnInicio);
        add(panelSur, BorderLayout.SOUTH);

        btnRegistrar.addActionListener(e -> registrarUsuario());
        limpiarCampos();
    }

    //dibuja la imagen de fondo
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (imagenFondo != null) {
            g.drawImage(imagenFondo, 0, 0, getWidth(), getHeight(), this);
        }
    }
    //cargar datos del usuario a modificar
    public void cargarDatosUsuario(Usuario usuario) {

        this.usuarioParaModificar = usuario;
        
        txtId.setText(String.valueOf(usuario.getId()));
        txtNombre.setText(usuario.getNombre());
        txtApellidoPaterno.setText(usuario.getApellidoPaterno());
        txtApellidoMaterno.setText(usuario.getApellidoMaterno());
        txtFechaNacimiento.setText(usuario.getFechaNacimiento().toString());
        txtDomicilio.setText(usuario.getDomicilio());
        comboGenero.setSelectedItem(usuario.getGenero());
        txtCelular.setText(usuario.getCelular());
        txtCurp.setText(usuario.getCurp());
        txtUsername.setText(usuario.getUsername());
        txtCorreo.setText(usuario.getCorreoElectronico());
        txtContrasena.setText(usuario.getContrasena());
        
        txtId.setEditable(false);
        btnRegistrar.setText("Guardar Cambios");
    }
    //metodo para registrar usuario
    private void registrarUsuario() {
        try {
            String nombre = txtNombre.getText().trim();
            String apellidoPaterno = txtApellidoPaterno.getText().trim();
            String apellidoMaterno = txtApellidoMaterno.getText().trim();
            String fechanac = txtFechaNacimiento.getText().trim(); // Obtener fecha como texto
            String domicilio = txtDomicilio.getText().trim();
            String genero = (String) comboGenero.getSelectedItem();
            String celular = txtCelular.getText().trim();
            String curp = txtCurp.getText().trim();
            int id=1;
            String username = txtUsername.getText().trim();
            String correo = txtCorreo.getText().trim();
            
            String contrasena = new String(txtContrasena.getPassword());

            if (nombre.isEmpty() || apellidoPaterno.isEmpty() || apellidoMaterno.isEmpty() ||
                fechanac.isEmpty() || domicilio.isEmpty() || celular.isEmpty() ||curp.isEmpty() ||
                username.isEmpty() || correo.isEmpty() || contrasena.isEmpty()) {

                JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
                return; 
            }

            
            if (usuarioParaModificar != null) {
                 id= usuarioParaModificar.getId();
            }
            LocalDate newfechanac = LocalDate.parse(fechanac);
            Usuario usuario = new Usuario(nombre, apellidoPaterno, apellidoMaterno, newfechanac,
                                          domicilio, genero, celular, curp, id , username, correo, contrasena);
            
            gestorUsuarios.registrarUsuario(usuario);
            

            JOptionPane.showMessageDialog(this, "Usuario guardado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarCampos();
            framePrincipal.mostrarPanel("BIENVENIDA");

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "El formato de la fecha de nacimiento es incorrecto. Use YYYY-MM-DD.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ocurrió un error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    //limpiar campos del formulario
    private void limpiarCampos() {
        //txtId.setText(String.valueOf(gestorUsuarios.generarSiguienteId()));
        txtNombre.setText("");
        txtApellidoPaterno.setText("");
        txtApellidoMaterno.setText("");
        txtFechaNacimiento.setText("");
        txtDomicilio.setText("");
        comboGenero.setSelectedIndex(0);
        txtCelular.setText("");
        txtCurp.setText("");
        txtUsername.setText("");
        txtCorreo.setText("");
        txtContrasena.setText("");
        
        txtId.setEditable(false);
        btnRegistrar.setText("Registrar");
        this.usuarioParaModificar = null;
    }
    //agregar componentes al panel
    private void agregarComponente(JComponent componente, int x, int y, GridBagConstraints gbc, JPanel panel) {
        gbc.gridx = x; gbc.gridy = y;
        gbc.anchor = (componente instanceof JLabel) ? GridBagConstraints.EAST : GridBagConstraints.WEST;
        if(componente instanceof JLabel) {
            componente.setForeground(Color.WHITE);
        }
        panel.add(componente, gbc);
    }

    private void agregarComponente(JLabel etiqueta, int x, int y, Font fuente, GridBagConstraints gbc, JPanel panel) {
        etiqueta.setFont(fuente);
        agregarComponente(etiqueta, x, y, gbc, panel);
    }
    
    private JTextField crearTextField(Font fuente, Color fondo, Border borde) {
        JTextField textField = new JTextField(15);
        textField.setFont(fuente);
        textField.setBackground(fondo);
        textField.setBorder(borde);
        return textField;
    }
}