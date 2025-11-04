package interfaz;

import objetos.Usuario;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

// Panel para revisar modificar y eliminar usuariosm
public class RevisarUsuariosPanel extends JPanel {

    private Inicio framePrincipal;
    private JTable tablaUsuarios;
    private DefaultTableModel tableModel;
    private JTextField txtBusqueda;
    private TableRowSorter<DefaultTableModel> sorter;
    private JButton btnModificar, btnEliminar;
    private Image imagenFondo;
    private GestorUsuarios gestorUsuarios = new GestorUsuarios();
    ArrayList<Usuario> usuarios;
    //constructor del panel principal
    public RevisarUsuariosPanel(Inicio framePrincipal) {
        this.framePrincipal = framePrincipal;

        try {
            this.imagenFondo = new ImageIcon("src/imgs/fondousuarios.png").getImage();
        } catch (Exception e) {
            System.err.println("No se pudo cargar la imagen de fondo para RevisarUsuariosPanel.");
        }

        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // panel superior con el titulo
        JLabel lblTituloPrincipal = new JLabel("Consulta de Usuarios Registrados");
        lblTituloPrincipal.setFont(new Font("Sans Serif", Font.BOLD, 30));
        lblTituloPrincipal.setForeground(new Color(25, 25, 25)); // Texto oscuro para contraste
        lblTituloPrincipal.setHorizontalAlignment(SwingConstants.CENTER);
        lblTituloPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
        add(lblTituloPrincipal, BorderLayout.NORTH);

        // panel del formulario
        JPanel panelContenido = new JPanel(new BorderLayout(10, 10));
        panelContenido.setOpaque(false);

        // panel de busqueda
        JPanel panelBusqueda = new JPanel(new BorderLayout(5, 5));
        panelBusqueda.setOpaque(false);
        txtBusqueda = new JTextField();
        txtBusqueda.setBackground(Color.LIGHT_GRAY);
        txtBusqueda.setFont(new Font("Comic Sans MS", Font.BOLD, 14));
        JLabel lblBuscar = new JLabel("Buscar por Nombre o Username: ");
        lblBuscar.setForeground(Color.DARK_GRAY);
        lblBuscar.setFont(new Font("Comic Sans MS", Font.BOLD, 17));
        panelBusqueda.add(lblBuscar, BorderLayout.WEST);
        panelBusqueda.add(txtBusqueda, BorderLayout.CENTER);
        panelContenido.add(panelBusqueda, BorderLayout.NORTH);

        // tabla de Usuarios
        String[] columnas = {"ID Usuario", "Nombre Completo", "Username", "Correo", "Celular", "CURP"};
        tableModel = new DefaultTableModel(columnas, 0) {
             public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaUsuarios = new JTable(tableModel);

        // style para la tabla
        
        ((DefaultTableCellRenderer)tablaUsuarios.getDefaultRenderer(Object.class)).setOpaque(false);
        tablaUsuarios.getTableHeader().setOpaque(false);
        tablaUsuarios.getTableHeader().setBackground(new Color(70,70,70));
        tablaUsuarios.getTableHeader().setForeground(Color.WHITE);
        tablaUsuarios.setBackground(Color.GRAY);
        tablaUsuarios.setForeground(Color.WHITE);

        tablaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaUsuarios.setFont(new Font("Calibri", Font.PLAIN, 14));
        tablaUsuarios.setRowHeight(25);
        tablaUsuarios.getTableHeader().setFont(new Font("Calibri", Font.BOLD, 14));
        sorter = new TableRowSorter<>(tableModel);
        tablaUsuarios.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(tablaUsuarios);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        panelContenido.add(scrollPane, BorderLayout.CENTER);

        add(panelContenido, BorderLayout.CENTER);

        // panel inferior con boton modificar eliminar y volver
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setOpaque(false);

        JPanel panelBotonesAccion = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotonesAccion.setOpaque(false);
        btnModificar = new JButton("Modificar Usuario");
        btnEliminar = new JButton("Eliminar Usuario");
        btnModificar.setFont(new Font("Calibri", Font.BOLD, 14));
        btnEliminar.setFont(new Font("Calibri", Font.BOLD, 14));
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

        // listeners
        txtBusqueda.getDocument().addDocumentListener(new DocumentListener() {
             public void insertUpdate(DocumentEvent e) { filtrarTabla(); }
             public void removeUpdate(DocumentEvent e) { filtrarTabla(); }
             public void changedUpdate(DocumentEvent e) { filtrarTabla(); }
        });

        tablaUsuarios.getSelectionModel().addListSelectionListener(e -> {
            boolean filaSeleccionada = tablaUsuarios.getSelectedRow() != -1;
            btnModificar.setEnabled(filaSeleccionada);
            btnEliminar.setEnabled(filaSeleccionada);
        });

        btnEliminar.addActionListener(e -> {
            try {
                eliminarUsuario();
            } catch (SQLException e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }
        });
        btnModificar.addActionListener(e -> {
            try {
                modificarUsuario();
            } catch (SQLException e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }
        });
    }

    //dibuja la imagen de fondo
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (imagenFondo != null) {
            g.drawImage(imagenFondo, 0, 0, getWidth(), getHeight(), this);
        }
    }
    // actualizar tabla de usuariosm
    public void actualizarTabla() throws SQLException {
        tableModel.setRowCount(0);
        usuarios = gestorUsuarios.cargarUsuarios();
        for (Usuario usuario : usuarios) {
            String nombreCompleto = usuario.getNombre() + " " + usuario.getApellidoPaterno() + " " + usuario.getApellidoMaterno();
            tableModel.addRow(new Object[]{
                usuario.getId(),
                nombreCompleto,
                usuario.getUsername(),
                usuario.getCorreoElectronico(),
                usuario.getCelular(),
                usuario.getCurp()
            });
        }
    }
    // filtrar tabla de usuarios
    private void filtrarTabla() {
        String texto = txtBusqueda.getText();
        if (texto.trim().length() == 0) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + texto, 1, 2));
        }
    }
    // eliminar usuario seleccionado
    private void eliminarUsuario() throws SQLException { //yasat
        int filaVista = tablaUsuarios.getSelectedRow();
        if (filaVista == -1) {
            return;
        }

        int filaModelo = tablaUsuarios.convertRowIndexToModel(filaVista);
        int idUsuario = (int) tableModel.getValueAt(filaModelo, 0);
        String nombre = (String) tableModel.getValueAt(filaModelo, 1);
        
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Estás seguro de que deseas eliminar al usuario '" + nombre + "'?\nEsta acción es permanente.",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirmacion == JOptionPane.YES_OPTION) {
            // eliminar usuario del archivo
            gestorUsuarios.eliminarsuario(idUsuario);
            usuarios = gestorUsuarios.cargarUsuarios();
            JOptionPane.showMessageDialog(this, "Usuario eliminado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            actualizarTabla();
        }
    }
    // modificar usuario seleccionado
    private void modificarUsuario() throws SQLException {
        int filaVista = tablaUsuarios.getSelectedRow();
        if (filaVista == -1) return;

        int filaModelo = tablaUsuarios.convertRowIndexToModel(filaVista);
        int idUsuario = (int) tableModel.getValueAt(filaModelo, 0);

        usuarios = gestorUsuarios.cargarUsuarios();
        Usuario usuarioParaModificar = gestorUsuarios.traerUsuario(idUsuario);

        if (usuarioParaModificar != null) {
            framePrincipal.mostrarPanelModificarUsuario(usuarioParaModificar);
        }
    }
}