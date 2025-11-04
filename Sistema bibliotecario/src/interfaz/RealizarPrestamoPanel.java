package interfaz;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import objetos.Libro;
import objetos.Prestamo;
import objetos.Usuario;

//panel de formulario de prestamo
public class RealizarPrestamoPanel extends JPanel {

    
    private JTextField txtIsbnBusqueda, txtIdUsuarioBusqueda;
    private JTextArea areaInfoLibro, areaInfoUsuario;
    private JTable tablaResultadosLibro, tablaResultadosUsuario;
    private DefaultTableModel modelLibro, modelUsuario;
    private JScrollPane scrollResultadosLibro, scrollResultadosUsuario;
    private JRadioButton radio7dias, radio15dias, radio30dias;
    private JButton btnConfirmarPrestamo;
    private Inicio framePrincipal;
    private GestorPrestamos GestorPrestamos = new GestorPrestamos();
    private GestorUsuarios GestorUsuarios = new GestorUsuarios();
    private GestorLibros GestorLibros = new GestorLibros();

    //  Variables de estado
    private Libro libroSeleccionado = null;
    private Usuario usuarioSeleccionado = null;
    private ArrayList<Libro> todosLosLibros;
    private ArrayList<Usuario> todosLosUsuarios;
    private Image imagenFondo;

    public RealizarPrestamoPanel(Inicio framePrincipal) throws SQLException {
        this.framePrincipal = framePrincipal;

        try {
            this.imagenFondo = new ImageIcon("src/imgs/fondopresstamo.png").getImage();
        } catch (Exception e) {
            System.err.println("No se pudo cargar la imagen de fondo para RealizarPrestamoPanel.");
        }

        actualizarDatos();

        Font fuenteTituloSeccion = new Font("Calibri", Font.BOLD, 18);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // titulo
        JLabel lblTituloPrincipal = new JLabel("Realizar un Nuevo Préstamo");
        lblTituloPrincipal.setFont(new Font("Calibri", Font.BOLD, 28));
        lblTituloPrincipal.setForeground(Color.WHITE);
        lblTituloPrincipal.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(10, 10, 20, 10);
        add(lblTituloPrincipal, gbc);

        // -Bussqueda de ibro
        JPanel panelBusquedaLibro = crearPanelSeccion("Paso 1: Buscar Libro", fuenteTituloSeccion);
        txtIsbnBusqueda = new JTextField(20);
        panelBusquedaLibro.add(new JLabel("Buscar por ISBN o Título:"), crearGbc(0, 0, GridBagConstraints.EAST));
        panelBusquedaLibro.add(txtIsbnBusqueda, crearGbc(1, 0, GridBagConstraints.WEST));
        modelLibro = new DefaultTableModel(new String[]{"ISBN", "Título"}, 0) {
              public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaResultadosLibro = new JTable(modelLibro);
        scrollResultadosLibro = new JScrollPane(tablaResultadosLibro);
        scrollResultadosLibro.setPreferredSize(new Dimension(300, 80));
        scrollResultadosLibro.setVisible(false);
        panelBusquedaLibro.add(scrollResultadosLibro, crearGbc(1, 1, GridBagConstraints.WEST));
        areaInfoLibro = new JTextArea(3, 30);
        areaInfoLibro.setFont(new Font("Calibri", Font.PLAIN, 16));
        areaInfoLibro.setEditable(false);
        panelBusquedaLibro.add(new JScrollPane(areaInfoLibro), crearGbc(0, 2, GridBagConstraints.CENTER, 2));
        gbc.gridy = 1; add(panelBusquedaLibro, gbc);

        //  Busqueda de suario 
        JPanel panelBusquedaUsuario = crearPanelSeccion("Paso 2: Buscar Usuario", fuenteTituloSeccion);
        txtIdUsuarioBusqueda = new JTextField(20);
        panelBusquedaUsuario.add(new JLabel("Buscar por ID o Nombre:"), crearGbc(0, 0, GridBagConstraints.EAST));
        panelBusquedaUsuario.add(txtIdUsuarioBusqueda, crearGbc(1, 0, GridBagConstraints.WEST));
        modelUsuario = new DefaultTableModel(new String[]{"ID", "Nombre"}, 0){
              public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaResultadosUsuario = new JTable(modelUsuario);
        scrollResultadosUsuario = new JScrollPane(tablaResultadosUsuario);
        scrollResultadosUsuario.setPreferredSize(new Dimension(300, 80));
        scrollResultadosUsuario.setVisible(false);
        panelBusquedaUsuario.add(scrollResultadosUsuario, crearGbc(1, 1, GridBagConstraints.WEST));
        areaInfoUsuario = new JTextArea(2, 30);
        areaInfoUsuario.setFont(new Font("Calibri", Font.PLAIN, 16));
        areaInfoUsuario.setEditable(false);
        panelBusquedaUsuario.add(new JScrollPane(areaInfoUsuario), crearGbc(0, 2, GridBagConstraints.CENTER, 2));
        gbc.gridy = 2; add(panelBusquedaUsuario, gbc);
        
        // Panel plazo 
        JPanel panelConfirmacion = crearPanelSeccion("Paso 3: Plazo y Confirmacion", fuenteTituloSeccion);
        radio7dias = new JRadioButton("7 Días"); radio7dias.setOpaque(false);
        radio15dias = new JRadioButton("15 Días"); radio15dias.setOpaque(false);
        radio30dias = new JRadioButton("30 Días"); radio30dias.setOpaque(false);
        radio15dias.setSelected(true);
        ButtonGroup grupoPlazo = new ButtonGroup();
        grupoPlazo.add(radio7dias); grupoPlazo.add(radio15dias); grupoPlazo.add(radio30dias);
        JPanel panelRadios = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelRadios.setOpaque(false);
        panelRadios.add(radio7dias); panelRadios.add(radio15dias); panelRadios.add(radio30dias);
        panelConfirmacion.add(new JLabel("Plazo de Préstamo:"), crearGbc(0, 0, GridBagConstraints.EAST));
        panelConfirmacion.add(panelRadios, crearGbc(1, 0, GridBagConstraints.WEST));
        btnConfirmarPrestamo = new JButton("Confirmar Préstamo");
        panelConfirmacion.add(btnConfirmarPrestamo, crearGbc(1, 1, GridBagConstraints.EAST));
        gbc.gridy = 3; add(panelConfirmacion, gbc);
        
        //  panel boton  inicio
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JButton btnInicio = new JButton("<< Volver a Inicio");
        btnInicio.setFont(new Font("Calibri", Font.BOLD, 14));
        btnInicio.addActionListener(e -> framePrincipal.mostrarPanel("BIENVENIDA"));
        gbc.gridy = 4; gbc.anchor = GridBagConstraints.WEST; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.NONE;
        add(btnInicio, gbc);

        busquedaDinamica(txtIsbnBusqueda, modelLibro, scrollResultadosLibro, tablaResultadosLibro, "libro");
        busquedaDinamica(txtIdUsuarioBusqueda, modelUsuario, scrollResultadosUsuario, tablaResultadosUsuario, "usuario");
        btnConfirmarPrestamo.addActionListener(e -> {
            try {
                confirmarPrestamo();
            } catch (SQLException e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }
        });
        resetearFormulario();
    }
    
    //dibujar imagen de fondo
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (imagenFondo != null) {
            g.drawImage(imagenFondo, 0, 0, getWidth(), getHeight(), this);
        }
    }
    //cargar datos de libros y usuarios
    public void actualizarDatos() throws SQLException {
        this.todosLosLibros = GestorLibros.cargarLibros();
        this.todosLosUsuarios = GestorUsuarios.cargarUsuarios();
    }
    //busqueda dinamica de libros y usuarios
    private void busquedaDinamica(JTextField searchField, DefaultTableModel model, JScrollPane scroll, JTable table, String type) {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void insertUpdate(DocumentEvent e) { filter(); }
            
            public void filter() {
                String term = searchField.getText().toLowerCase().trim();
                model.setRowCount(0);
                if (term.isEmpty()) {
                    scroll.setVisible(false);
                } else {
                    if ("libro".equals(type)) {
                        ArrayList<Libro> filtered = todosLosLibros.stream()
                            .filter(l -> l.getIsbn().toLowerCase().contains(term) || l.getTitulo().toLowerCase().contains(term))
                            .collect(Collectors.toCollection(ArrayList::new));
                        filtered.forEach(l -> model.addRow(new Object[]{l.getIsbn(), l.getTitulo()}));
                    } else {
                        ArrayList<Usuario> filtered = todosLosUsuarios.stream()
                            .filter(u -> String.valueOf(u.getId()).contains(term) || u.getNombre().toLowerCase().contains(term))
                            .collect(Collectors.toCollection(ArrayList::new));
                        filtered.forEach(u -> model.addRow(new Object[]{u.getId(), u.getNombre() + " " + u.getApellidoPaterno()}));
                    }
                    scroll.setVisible(model.getRowCount() > 0);
                }
                RealizarPrestamoPanel.this.revalidate();
                RealizarPrestamoPanel.this.repaint();
            }
        });
        // evento de seleccion en la tabla
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    int fila = table.getSelectedRow();
                    if (fila == -1) return;
                    
                    if ("libro".equals(type)) {
                        String isbn = (String) model.getValueAt(fila, 0);
                        seleccionarLibro(isbn);
                    } else {
                        int idUsuario = (int) model.getValueAt(fila, 0);
                        seleccionarUsuario(idUsuario);
                    }
                    searchField.setText("");
                    scroll.setVisible(false);
                }
            }
        });
    }
    // metodo para seleccionar libro
    private void seleccionarLibro(String isbn) {
       Libro libro = GestorLibros.traerlibro(isbn);
        if (libro != null) {
           // Libro libro = libroOpt.get();
            if (libro.getNumeroEjemplares() > 0) {
                libroSeleccionado = libro;
                areaInfoLibro.setText("Título: " + libro.getTitulo() + "\nAutor: " + libro.getAutor() + "\n\nDisponibles: " + libro.getNumeroEjemplares());
                areaInfoLibro.setForeground(new Color(0, 100, 0));
            } else {
                libroSeleccionado = null;
                areaInfoLibro.setText("Libro encontrado, pero sin ejemplares disponibles.");
                areaInfoLibro.setForeground(Color.RED);
            }
        }else{
            areaInfoLibro.setText("Libro no encontrado.");
            areaInfoLibro.setForeground(Color.RED);
        }

        verificarEstadoConfirmacion();
    }
    // metodo para seleccionar usuario
    private void seleccionarUsuario(int idUsuario) {
        Usuario usuarioOpt = GestorUsuarios.traerUsuario(idUsuario);
        if (usuarioOpt != null) {
            usuarioSeleccionado = usuarioOpt;
            areaInfoUsuario.setText("Nombre: " + usuarioSeleccionado.getNombre() + " " + usuarioSeleccionado.getApellidoPaterno() + "\nUsername: " + usuarioSeleccionado.getUsername());
            areaInfoUsuario.setForeground(new Color(0, 100, 0));
        }
        verificarEstadoConfirmacion();
    }
    //metodo para confirmar prestamo
    private void confirmarPrestamo() throws SQLException {
        if (libroSeleccionado == null || usuarioSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un libro disponible y un usuario válido.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        //seleccionar plazo de prestamo
        int diasDePrestamo;
        if (radio7dias.isSelected()) {
            diasDePrestamo = 7;
        } else if (radio30dias.isSelected()) {
            diasDePrestamo = 30;
        } else {
            diasDePrestamo = 15;
        }
        
        LocalDate fechaDevolucion = LocalDate.now().plusDays(diasDePrestamo);
        //paneles de confirmacion
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "Confirmar préstamo de:\nLibro: " + libroSeleccionado.getTitulo() + "\nUsuario: " + usuarioSeleccionado.getNombre() +
                "\n\nFecha de Devolucion: " + fechaDevolucion, "Confirmar Préstamo", JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {

            GestorLibros.actualizar_ejemplares(libroSeleccionado.getIsbn(),"-");
            //GestorLibros.actualizar_ejemplares("-");

            //ArrayList<Prestamo> listaPrestamos = GestorPrestamos.cargarprestamos();
            //String nuevoId = "PR-" + (listaPrestamos.size() + System.currentTimeMillis() % 1000);
            Prestamo nuevoPrestamo = new Prestamo("", libroSeleccionado.getIsbn(), usuarioSeleccionado.getId(), LocalDate.now(), fechaDevolucion, false);
            
            //listaPrestamos.add(nuevoPrestamo);
            GestorPrestamos.registrarPrestamo(nuevoPrestamo);

            JOptionPane.showMessageDialog(this, "Préstamo registrado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            resetearFormulario();
        }
    }
    //verificar estado de confirmacion de prestamo
    private void verificarEstadoConfirmacion() {
        btnConfirmarPrestamo.setEnabled(libroSeleccionado != null && usuarioSeleccionado != null);
    }
    //limpiar formulario
    private void resetearFormulario() {
        txtIsbnBusqueda.setText("");
        txtIdUsuarioBusqueda.setText("");
        areaInfoLibro.setText("Busque y seleccione un libro...");
        areaInfoUsuario.setText("Busque y seleccione un usuario...");
        areaInfoLibro.setForeground(Color.GRAY);
        areaInfoUsuario.setForeground(Color.GRAY);
        libroSeleccionado = null;
        usuarioSeleccionado = null;
        verificarEstadoConfirmacion();
    }
    //panel de seccion
    private JPanel crearPanelSeccion(String titulo, Font fuente) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(225, 215, 200)); 
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), titulo, TitledBorder.LEFT, TitledBorder.TOP, fuente, new Color(80, 50, 20)));
        return panel;
    }
    //configuracion de gridbag
    private GridBagConstraints crearGbc(int x, int y, int ancla, int... ancho) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = x; gbc.gridy = y; gbc.anchor = ancla;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = (x > 0) ? 1.0 : 0.0;
        if (ancho.length > 0) {
            gbc.gridwidth = ancho[0];
        }
        return gbc;
    }
}