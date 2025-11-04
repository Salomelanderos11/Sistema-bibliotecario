package interfaz;

import objetos.Libro;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
// panel para revisar libros y modificarlos
public class RevisarLibrosPanel extends JPanel {

    private JTextField txtBusqueda;
    private JTable tablaLibros;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JScrollPane scrollPane;
    private JLabel lblMensajeVacio;
    
    private JButton btnModificar, btnEliminar;
    private Inicio framePrincipal;

    private GestorLibros GestorLibros = new GestorLibros();

    // variable para la imagen de fondo
    private Image imagenFondo;
    // constructor del panel
    public RevisarLibrosPanel(Inicio framePrincipal) {
        this.framePrincipal = framePrincipal;

        // crgar la imagen de fondo 
        try {
            this.imagenFondo = new ImageIcon("src/imgs/fondolibros.png").getImage();
        } catch (Exception e) {
            System.err.println("No se pudo cargar la imagen de fondo para RevisarLibrosPanel.");
        }

        // --- Configuración del Panel Principal ---
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // --- Título en la parte NORTE ---
        JLabel lblTituloPrincipal = new JLabel("Consulta de Inventario de Libros");
        lblTituloPrincipal.setFont(new Font("Calibri", Font.BOLD, 28));
        lblTituloPrincipal.setForeground(Color.WHITE); // Texto blanco para contraste
        lblTituloPrincipal.setHorizontalAlignment(SwingConstants.CENTER);
        lblTituloPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
        add(lblTituloPrincipal, BorderLayout.NORTH);

        // --- Panel Central para la Tabla y Búsqueda ---
        JPanel panelContenido = new JPanel(new BorderLayout(10, 10));
        panelContenido.setOpaque(false); // Hacer transparente
        
        // Panel de Búsqueda
        JPanel panelBusqueda = new JPanel(new BorderLayout(5, 5));
        panelBusqueda.setOpaque(false);
        txtBusqueda = new JTextField();
        txtBusqueda.setFont(new Font("Calibri", Font.PLAIN, 20));
        JLabel lblBuscar = new JLabel("Buscar por Título o Autor: ");
        lblBuscar.setFont(new Font("Sans Serif", Font.BOLD, 20));
        lblBuscar.setForeground(Color.white); // Texto blanco
        panelBusqueda.add(lblBuscar, BorderLayout.WEST);
        panelBusqueda.add(txtBusqueda, BorderLayout.CENTER);
        panelContenido.add(panelBusqueda, BorderLayout.NORTH);

        // Tabla de Libros
        String[] columnas = {"ISBN", "Título", "Autor", "Editorial", "Edición", "Género", "Año", "Ejemplares"};
        tableModel = new DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaLibros = new JTable(tableModel);

        // Configuración de la tabla
        tablaLibros.setFont(new Font("Sans Serif", Font.PLAIN, 15));
        ((DefaultTableCellRenderer)tablaLibros.getDefaultRenderer(Object.class)).setOpaque(false);
        tablaLibros.setBackground( Color.GRAY );
        tablaLibros.getTableHeader().setOpaque(false);
        tablaLibros.getTableHeader().setBackground(new Color(70,70,70)); 
        tablaLibros.getTableHeader().setForeground(Color.WHITE);
        tablaLibros.setForeground(Color.BLACK); 
        

        
        tablaLibros.setRowHeight(25);
        tablaLibros.getTableHeader().setFont(new Font("Sans Serif", Font.BOLD, 16));
        tablaLibros.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sorter = new TableRowSorter<>(tableModel);
        tablaLibros.setRowSorter(sorter);

        scrollPane = new JScrollPane(tablaLibros);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false); 

        lblMensajeVacio = new JLabel("No se encontraron libros que coincidan con la búsqueda.");
        // mensaje si no hay libros
        panelContenido.add(scrollPane, BorderLayout.CENTER);

        add(panelContenido, BorderLayout.CENTER);

        // panel inferior y boton de volver al inicio
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setOpaque(false);
        
        JPanel panelBotonesAccion = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotonesAccion.setOpaque(false);
        btnModificar = new JButton("Modificar Libro");
        btnEliminar = new JButton("Eliminar Libro");
        btnModificar.setFont(new Font("Calibri", Font.BOLD, 16));
        btnEliminar.setFont(new Font("Calibri", Font.BOLD, 16));
        btnModificar.setEnabled(false);
        btnEliminar.setEnabled(false);
        panelBotonesAccion.add(btnModificar);
        panelBotonesAccion.add(btnEliminar);
        
        JPanel panelVolver = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelVolver.setOpaque(false);
        JButton btnInicio = new JButton("<< Volver a Inicio");
        btnInicio.setFont(new Font("Calibri", Font.BOLD, 14));
        btnInicio.addActionListener(e -> framePrincipal.mostrarPanel("BIENVENIDA"));
        panelVolver.add(btnInicio);

        panelInferior.add(panelVolver, BorderLayout.WEST);
        panelInferior.add(panelBotonesAccion, BorderLayout.EAST);
        add(panelInferior, BorderLayout.SOUTH);

        // cargar los libros desde el archivo
        txtBusqueda.getDocument().addDocumentListener(new DocumentListener() {
             public void insertUpdate(DocumentEvent e) { filtrarTabla(); }
             public void removeUpdate(DocumentEvent e) { filtrarTabla(); }
             public void changedUpdate(DocumentEvent e) { filtrarTabla(); }
        });

        tablaLibros.getSelectionModel().addListSelectionListener(e -> {
            boolean filaSeleccionada = tablaLibros.getSelectedRow() != -1;
            btnModificar.setEnabled(filaSeleccionada);
            btnEliminar.setEnabled(filaSeleccionada);
        });
        
        btnEliminar.addActionListener(e -> eliminarLibroSeleccionado());
        btnModificar.addActionListener(e -> modificarLibroSeleccionado());
    }

    // dibujar la imagen de fondo
    
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (imagenFondo != null) {
            g.drawImage(imagenFondo, 0, 0, getWidth(), getHeight(), this);
        }
    }
    //
    // eliminar libro seleccionado
    private void eliminarLibroSeleccionado() {
        int filaVista = tablaLibros.getSelectedRow();
        if (filaVista == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, selecciona un libro para eliminar.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int filaModelo = tablaLibros.convertRowIndexToModel(filaVista);
        //String isbnParaBorrar = (String) tableModel.getValueAt(filaModelo, 0);
        String titulo = (String) tableModel.getValueAt(filaModelo, 1);

        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Estás seguro de que deseas eliminar el libro '" + titulo + "'?",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirmacion == JOptionPane.YES_OPTION) {
            GestorLibros.eliminar_libro(titulo);
            
            cargarLibrosDesdeArchivo(); // recargar la tabla para reflejar el cambio
            JOptionPane.showMessageDialog(this, "Libro eliminado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    // modificar libro seleccionado
    private void modificarLibroSeleccionado() {
        int filaVista = tablaLibros.getSelectedRow();
        if (filaVista == -1) {
             JOptionPane.showMessageDialog(this, "Por favor, selecciona un libro para modificar.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int filaModelo = tablaLibros.convertRowIndexToModel(filaVista);
        String isbn = (String) tableModel.getValueAt(filaModelo, 0);

        ArrayList<Libro> listaLibros = GestorLibros.cargarLibros();
        /*Libro libroParaModificar = listaLibros.stream()
            .filter(l -> l.getIsbn().equals(isbn))
            .findFirst()
            .orElse(null);
*/
        Libro libroParaModificar = GestorLibros.traerlibro(isbn); 

        if (libroParaModificar != null) {
            framePrincipal.mostrarPanelModificarLibro(libroParaModificar);
        }
    }

    // cargar libros desde el archivo
    public void cargarLibrosDesdeArchivo() {
        tableModel.setRowCount(0);
        ArrayList<Libro> todosLosLibros = GestorLibros.cargarLibros();
        
        for (Libro libro : todosLosLibros) {
            tableModel.addRow(new Object[]{
                libro.getIsbn(), libro.getTitulo(), libro.getAutor(), libro.getEditorial(),
                libro.getEdicion(), libro.getGenero(), libro.getAnioPublicacion(), libro.getNumeroEjemplares()
            });
        }
        filtrarTabla(); 
    }
    
    // filtrar la tabla de libros
    private void filtrarTabla() {
        String texto = txtBusqueda.getText();
        
        if (texto.trim().length() == 0) {
            sorter.setRowFilter(null);
        } else {
            // filtrar por titulo o autor
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + texto, 1, 2));
        }

        if (tablaLibros.getRowCount() == 0) {
            scrollPane.setViewportView(lblMensajeVacio);
        } else {
            scrollPane.setViewportView(tablaLibros);
        }
    }
}