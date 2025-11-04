package interfaz;
import java.awt.*;
import java.sql.SQLException;

import javax.swing.*;
import objetos.Libro;
import objetos.Usuario;

// frame prinipal donde se agregan todos los paneles
public class Inicio extends JFrame {

    private CardLayout cardLayout;
    private JPanel panelContenedor;

    // Paneles del sistema
    private RegistroUsuarioPanel panelRegistroUsuario;
    private RevisarUsuariosPanel panelRevisarUsuarios;
    private RegistroLibroPanel panelRegistroLibro;
    private RevisarLibrosPanel panelRevisarLibros;
    private RealizarPrestamoPanel panelRealizarPrestamo;
    private ConsultarPrestamosPanel panelConsultarPrestamos;

    public Inicio() throws SQLException {
        setTitle("Sistema de Gestión Bibliotecario");
        setSize(900, 800);
        setResizable(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        panelContenedor = new JPanel(cardLayout);

        //Agregar todos los paneles
        JPanel panelBienvenida = crearPanelBienvenida();
        panelRegistroUsuario = new RegistroUsuarioPanel(this);
        panelRevisarUsuarios = new RevisarUsuariosPanel(this);
        panelRegistroLibro = new RegistroLibroPanel(this);
        panelRevisarLibros = new RevisarLibrosPanel(this);
        panelRealizarPrestamo = new RealizarPrestamoPanel(this);
        panelConsultarPrestamos = new ConsultarPrestamosPanel(this);

        // insertar paneles a al contenedor prin
        panelContenedor.add(panelBienvenida, "BIENVENIDA");
        panelContenedor.add(panelRegistroUsuario, "REGISTRO_USUARIO");
        panelContenedor.add(panelRevisarUsuarios, "REVISAR_USUARIOS");
        panelContenedor.add(panelRegistroLibro, "REGISTRO_LIBRO");
        panelContenedor.add(panelRevisarLibros, "REVISAR_LIBROS");
        panelContenedor.add(panelRealizarPrestamo, "REALIZAR_PRESTAMO");
        panelContenedor.add(panelConsultarPrestamos, "CONSULTAR_PRESTAMOS");

        add(panelContenedor, BorderLayout.CENTER);
    }

    
    public void mostrarPanel(String nombrePanel) {
        cardLayout.show(panelContenedor, nombrePanel);
    }

    //PANEL DE PRINCIPA
    private JPanel crearPanelBienvenida() {
        
        PanelFondo panel = new PanelFondo("src/imgs/fondo.png");
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        // TITULO
        JLabel tituloPrincipal = new JLabel("Sistema de Gestión Bibliotecario");
        tituloPrincipal.setFont(new Font("Georgia", Font.BOLD, 52));
        tituloPrincipal.setForeground(new Color(250, 189, 5)); 
        tituloPrincipal.setHorizontalAlignment(SwingConstants.CENTER);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 40, 10);
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(tituloPrincipal, gbc);

        //  Panel de botones 
        JPanel panelBotones = new JPanel(new GridLayout(1, 3, 40, 40));
        panelBotones.setOpaque(false);

        //  Boton libros 
        JPopupMenu menuLibros = new JPopupMenu();
        JMenuItem registrarLibroItem = new JMenuItem("Registrar Libro Nuevo");
        registrarLibroItem.addActionListener(e -> mostrarPanel("REGISTRO_LIBRO"));
        JMenuItem revisarLibrosItem = new JMenuItem("Consultar Inventario");
        revisarLibrosItem.addActionListener(e -> {
            panelRevisarLibros.cargarLibrosDesdeArchivo();
            mostrarPanel("REVISAR_LIBROS");
        });
        menuLibros.add(registrarLibroItem);
        menuLibros.add(revisarLibrosItem);
        JButton btnLibros = crearBotonNavegacion("Libros", "src/imgs/libros.png");
        btnLibros.addActionListener(e -> menuLibros.show(btnLibros, 0, btnLibros.getHeight()));

        //  Boton Usuarios 
        JPopupMenu menuUsuarios = new JPopupMenu();
        JMenuItem registrarUsuarioItem = new JMenuItem("Registrar Usuario Nuevo");
        registrarUsuarioItem.addActionListener(e -> mostrarPanel("REGISTRO_USUARIO"));
        JMenuItem revisarUsuariosItem = new JMenuItem("Consultar Usuarios");
        revisarUsuariosItem.addActionListener(e -> {
            try {
                panelRevisarUsuarios.actualizarTabla();
            } catch (SQLException e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }
            mostrarPanel("REVISAR_USUARIOS");
        });
        menuUsuarios.add(registrarUsuarioItem);
        menuUsuarios.add(revisarUsuariosItem);
        JButton btnUsuarios = crearBotonNavegacion("Usuarios", "src/imgs/usuarios.png");
        btnUsuarios.addActionListener(e -> menuUsuarios.show(btnUsuarios, 0, btnUsuarios.getHeight()));

        //  Boton prestmos
        JPopupMenu menuPrestamos = new JPopupMenu();
        JMenuItem realizarPrestamoItem = new JMenuItem("Realizar Préstamo");
        realizarPrestamoItem.addActionListener(e -> {
            try {
                panelRealizarPrestamo.actualizarDatos();
            } catch (SQLException e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }
            mostrarPanel("REALIZAR_PRESTAMO");
        });
        JMenuItem consultarPrestamosItem = new JMenuItem("Consultar Préstamos");
        consultarPrestamosItem.addActionListener(e -> {
            try {
                panelConsultarPrestamos.actualizarTabla();
            } catch (SQLException e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }
            mostrarPanel("CONSULTAR_PRESTAMOS");
        });
        menuPrestamos.add(realizarPrestamoItem);
        menuPrestamos.add(consultarPrestamosItem);
        JButton btnPrestamos = crearBotonNavegacion("Préstamos", "src/imgs/prestamo.png");
        btnPrestamos.addActionListener(e -> menuPrestamos.show(btnPrestamos, 0, btnPrestamos.getHeight()));
        
        panelBotones.add(btnLibros);
        panelBotones.add(btnUsuarios);
        panelBotones.add(btnPrestamos);

        gbc.gridy = 1;
        gbc.insets = new Insets(10, 10, 10, 10);
        panel.add(panelBotones, gbc);
        
        return panel;
    }

    // botones de navegacion
    private JButton crearBotonNavegacion(String texto, String rutaIcono) {
        
        JButton boton = new JButton(texto);
        try {
            ImageIcon iconoOriginal = new ImageIcon(rutaIcono);
            Image imagenOriginal = iconoOriginal.getImage();
            Image imagenEscalada = imagenOriginal.getScaledInstance(128, 128, Image.SCALE_SMOOTH);
            boton.setIcon(new ImageIcon(imagenEscalada));
        } catch (Exception e) {
            System.err.println("No se pudo cargar el icono: " + rutaIcono);
        }
        
        boton.setFont(new Font("Algerian", Font.BOLD, 22));
        boton.setForeground(Color.darkGray);
       
        boton.setBackground(new Color(139, 69, 19));
        
        boton.setVerticalTextPosition(SwingConstants.BOTTOM);
        boton.setHorizontalTextPosition(SwingConstants.CENTER);
        boton.setFocusPainted(false);
        
        boton.setBorder(BorderFactory.createEtchedBorder()); 
        boton.setPreferredSize(new Dimension(220, 220));
        
        return boton;
    }

   
    

    //panel modificar libro
    public void mostrarPanelModificarLibro(Libro libro) {
        panelRegistroLibro.cargarDatosLibro(libro);
        mostrarPanel("REGISTRO_LIBRO");
    }

    //PANEL MODIFICAR USUARIO
    public void mostrarPanelModificarUsuario(Usuario usuario) {
        panelRegistroUsuario.cargarDatosUsuario(usuario);
        mostrarPanel("REGISTRO_USUARIO");
    }

   //MAIN
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> {
            try {
                new Inicio().setVisible(true);
            } catch (SQLException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        });
    }
}