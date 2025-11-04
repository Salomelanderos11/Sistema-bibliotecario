package interfaz;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import objetos.Libro;
import objetos.Prestamo;
import objetos.Usuario;

// panel consulta de prestamos
public class ConsultarPrestamosPanel extends JPanel {

    private JTable tablaPrestamos;
    private DefaultTableModel tableModel;
    private JButton btnMarcarDevuelto, btnModificarFecha, btnEliminar;
    private JComboBox<String> comboFiltro;
    private Inicio framePrincipal;
    private Image imagenFondo;
    private GestorPrestamos GestorPrestamos = new GestorPrestamos();
    private GestorUsuarios gestorUsuarios = new GestorUsuarios();
    private GestorLibros GestorLibros = new GestorLibros();

    public ConsultarPrestamosPanel(Inicio framePrincipal) {
        this.framePrincipal = framePrincipal;

        try {
            this.imagenFondo = new ImageIcon("src/imgs/fondopresstamo.png").getImage();
        } catch (Exception e) {
            System.err.println("No se pudo cargar la imagen de fondo para ConsultarPrestamosPanel.");
        }

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel de titulo
        JPanel panelSuperior = new JPanel(new BorderLayout(10, 10));
        panelSuperior.setOpaque(false);
        
        JLabel titulo = new JLabel("Historial y Estado de Préstamos");
        titulo.setFont(new Font("Calibri", Font.BOLD, 28));
        titulo.setForeground(Color.WHITE);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        panelSuperior.add(titulo, BorderLayout.NORTH);

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelFiltros.setOpaque(false);
        
        String[] opcionesFiltro = {"Activos", "Vencidos", "Devueltos", "Todos"};
        comboFiltro = new JComboBox<>(opcionesFiltro);
        comboFiltro.setFont(new Font("Comic Sans MS", Font.BOLD, 14));
        
        JLabel lblMostrar = new JLabel("Mostrar préstamos:");
        lblMostrar.setFont(new Font("Comic Sans MS", Font.BOLD, 17));
        lblMostrar.setForeground(Color.WHITE);
        panelFiltros.add(lblMostrar);
        panelFiltros.add(comboFiltro);
        panelSuperior.add(panelFiltros, BorderLayout.CENTER);

        add(panelSuperior, BorderLayout.NORTH);

        // tabla principal
        String[] columnas = {"ID Préstamo", "Título del Libro", "Nombre del Usuario", "Fecha de Préstamo", "Fecha de Devolución", "Estado"};
        tableModel = new DefaultTableModel(columnas, 0) {
             public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaPrestamos = new JTable(tableModel);
        
        // style para tabla
        tablaPrestamos.setFont(new Font("Sans Serif", Font.PLAIN, 15));
        ((DefaultTableCellRenderer)tablaPrestamos.getDefaultRenderer(Object.class)).setOpaque(false);
        tablaPrestamos.getTableHeader().setOpaque(false);
        tablaPrestamos.getTableHeader().setBackground(new Color(70,70,70));
        tablaPrestamos.getTableHeader().setForeground(Color.WHITE);
        tablaPrestamos.setBackground(Color.GRAY);
        tablaPrestamos.setForeground(Color.BLACK);
        
        tablaPrestamos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaPrestamos.setRowHeight(25);
        tablaPrestamos.getTableHeader().setFont(new Font("Calibri", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(tablaPrestamos);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        add(scrollPane, BorderLayout.CENTER);
        
        //  Panel inferior
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setOpaque(false);

        JPanel panelBotonesAccion = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotonesAccion.setOpaque(false);
        btnMarcarDevuelto = new JButton("Marcar como Devuelto");
        btnModificarFecha = new JButton("Modificar Devolución");
        btnEliminar = new JButton("Eliminar Registro");
        panelBotonesAccion.add(btnMarcarDevuelto);
        panelBotonesAccion.add(btnModificarFecha);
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
        
        //  listeners
        comboFiltro.addActionListener(e -> {
            try {
                actualizarTabla();
            } catch (SQLException e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }
        });
        btnMarcarDevuelto.addActionListener(e -> {
            try {
                marcarComoDevuelto();
            } catch (SQLException e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }
        });
        btnModificarFecha.addActionListener(e -> {
            try {
                modificarFechaDevolucion();
            } catch (SQLException e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }
        });
        btnEliminar.addActionListener(e -> {
            try {
                eliminarPrestamo();
            } catch (SQLException e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }
        });
    }

   //dibujar imagen de fondo
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (imagenFondo != null) {
            g.drawImage(imagenFondo, 0, 0, getWidth(), getHeight(), this);
        }
    }
    // actualizar tabla
    public void actualizarTabla() throws SQLException {
        tableModel.setRowCount(0);
        ArrayList<Prestamo> prestamos = GestorPrestamos.cargarprestamos();
        Map<String, String> mapaTitulos = GestorLibros.cargarLibros().stream()
                .collect(Collectors.toMap(Libro::getIsbn, Libro::getTitulo, (t1, t2) -> t1));
        Map<Integer, String> mapaUsuarios = gestorUsuarios.cargarUsuarios().stream()
                .collect(Collectors.toMap(Usuario::getId, u -> u.getNombre() + " " + u.getApellidoPaterno(), (n1, n2) -> n1));

        String filtro = (String) comboFiltro.getSelectedItem();
        ArrayList<Prestamo> prestamosFiltrados = prestamos.stream()
            .filter(p -> {
                switch (filtro) {
                    case "Activos":   return !p.getDevuelto();
                    case "Vencidos":  return !p.getDevuelto() && p.getFechaDevolucion().isBefore(LocalDate.now());
                    case "Devueltos": return p.getDevuelto();
                    default:          return true;
                }
            }).collect(Collectors.toCollection(ArrayList::new));

        for (Prestamo p : prestamosFiltrados) {
            String titulo = mapaTitulos.getOrDefault(p.getIsbnLibro(), "N/A");
            String usuario = mapaUsuarios.getOrDefault(p.getIdUsuario(), "N/A");
            String estado = p.getDevuelto() ? "Devuelto" : "Activo";
            if (!p.getDevuelto() && p.getFechaDevolucion().isBefore(LocalDate.now())) {
                estado = "VENCIDO";
            }
            tableModel.addRow(new Object[]{ p.getIdPrestamo(), titulo, usuario, p.getFechaPrestamo(), p.getFechaDevolucion(), estado });
        }
    }
    // marcar prestamo como devuelto
    private void marcarComoDevuelto() throws SQLException {
        int fila = tablaPrestamos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un préstamo.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String id = (String) tableModel.getValueAt(fila, 0);
        //ArrayList<Prestamo> prestamos = GestorPrestamos.cargarPrestamos();
        Prestamo prestamoOpt = GestorPrestamos.traerPrestamo(id);
        
        if (prestamoOpt != null) {
            Prestamo p = prestamoOpt;
            if (p.getDevuelto()) {
                JOptionPane.showMessageDialog(this, "Este préstamo ya fue devuelto.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
           //| p.setDevuelto(true);
            GestorPrestamos.marcarDevuelto(p.getIdPrestamo());
            GestorLibros.actualizar_ejemplares(p.getIsbnLibro(),"+");
            
            JOptionPane.showMessageDialog(this, "Préstamo marcado como devuelto.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            actualizarTabla();
        }
    }


    //modificar devolucion
    private void modificarFechaDevolucion() throws SQLException {
        int fila = tablaPrestamos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un préstamo.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String id = (String) tableModel.getValueAt(fila, 0);
        // ArrayList<Prestamo> prestamos = GestorPrestamos.cargarPrestamos();
        Prestamo prestamoOpt = GestorPrestamos.traerPrestamo(id);

        if (prestamoOpt != null ) {
            Prestamo p = prestamoOpt;
            if (p.getDevuelto()) {
                JOptionPane.showMessageDialog(this, "No se puede modificar un préstamo devuelto.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String fecha = JOptionPane.showInputDialog(this, "Ingresa la nueva fecha (YYYY-MM-DD):", p.getFechaDevolucion().toString());
            if (fecha != null && !fecha.trim().isEmpty()) {
                try {
                   //p.setFechaDevolucion(LocalDate.parse(fecha.trim()));
                   if (GestorPrestamos.modificarfecha(id, fecha)) {
                   //GestorPrestamos.guardarPrestamos(prestamos);

                        JOptionPane.showMessageDialog(this, "Fecha actualizada.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                
                        actualizarTabla();
                    }
                    
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Formato de fecha incorrecto.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    // eliminar prestamo
    private void eliminarPrestamo() throws SQLException {
        int fila = tablaPrestamos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un préstamo.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String id = (String) tableModel.getValueAt(fila, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar este registro de forma permanente?", "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            //ArrayList<Prestamo> prestamos = GestorPrestamos.cargarprestamos();
            Prestamo prestamoOpt = GestorPrestamos.traerPrestamo(id);
            
            if (prestamoOpt != null && prestamoOpt.getDevuelto() ) {
                
                GestorLibros.eliminar_libro(id);
            }
            
            //prestamos.removeIf(p -> p.getIdPrestamo().equals(id));
            //GestorPrestamos.guardarPrestamos(prestamos);
            JOptionPane.showMessageDialog(this, "Registro eliminado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            actualizarTabla();
        }
    }
}