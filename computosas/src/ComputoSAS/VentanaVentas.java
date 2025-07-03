package ComputoSAS;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;

public class VentanaVentas extends JFrame {

    private Connection conexion;
    private JTable tablaProductos;
    private DefaultTableModel modeloProductos;
    private ArrayList<ItemVenta> carrito;
    private JTable tablaCarrito;
    private DefaultTableModel modeloCarrito;
    private VentanaPrincipal ventanaPrincipal;

    public VentanaVentas(Connection conexion, VentanaPrincipal ventanaPrincipal) {
        this.conexion = conexion;
        this.ventanaPrincipal = ventanaPrincipal;
        this.carrito = new ArrayList<>();

        setTitle("Ventas - Computo.SAS");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Fondo personalizado
        PanelConFondo fondo = new PanelConFondo("/imagenes/fondo.jpg");
        fondo.setLayout(new BorderLayout());
        setContentPane(fondo);

        // Logo centrado arriba
        ImageIcon iconoOriginal = new ImageIcon(getClass().getResource("/imagenes/logo.png"));
        Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(300, 150, Image.SCALE_SMOOTH);
        JLabel lblLogo = new JLabel(new ImageIcon(imagenEscalada));
        lblLogo.setHorizontalAlignment(JLabel.CENTER);
        lblLogo.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        fondo.add(lblLogo, BorderLayout.NORTH);

        // Panel productos
        JPanel panelProductos = new JPanel(new BorderLayout());
        panelProductos.setOpaque(false);
        modeloProductos = new DefaultTableModel(new String[]{"ID", "Nombre", "Precio", "Tipo"}, 0);
        tablaProductos = new JTable(modeloProductos);
        panelProductos.add(new JScrollPane(tablaProductos), BorderLayout.CENTER);

        JButton btnAgregar = new JButton("Agregar al Carrito");
        btnAgregar.addActionListener(e -> agregarAlCarrito());
        panelProductos.add(btnAgregar, BorderLayout.SOUTH);

        // Panel carrito
        JPanel panelCarrito = new JPanel(new BorderLayout());
        panelCarrito.setOpaque(false);
        modeloCarrito = new DefaultTableModel(new String[]{"ID", "Nombre", "Cantidad", "Precio"}, 0);
        tablaCarrito = new JTable(modeloCarrito);
        panelCarrito.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);

        JButton btnCobrar = new JButton("Proceder al Cobro");
        btnCobrar.addActionListener(e -> abrirVentanaCobro());
        panelCarrito.add(btnCobrar, BorderLayout.SOUTH);

        // SplitPane con productos y carrito
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelProductos, panelCarrito);
        splitPane.setDividerLocation(600);
        fondo.add(splitPane, BorderLayout.CENTER);

        // Panel inferior con botón volver
        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelInferior.setOpaque(false);
        JButton btnVolver = new JButton("Volver al Inicio");
        btnVolver.addActionListener(e -> {
            this.dispose();
            ventanaPrincipal.setVisible(true);
        });
        panelInferior.add(btnVolver);
        fondo.add(panelInferior, BorderLayout.SOUTH);

        cargarProductos();
    }

    private void cargarProductos() {
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, nombre, precio, descripcion FROM productos")) {

            while (rs.next()) {
                modeloProductos.addRow(new Object[]{
                        rs.getString("id"),
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        rs.getString("descripcion")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar productos: " + e.getMessage());
        }
    }

    private void agregarAlCarrito() {
        int fila = tablaProductos.getSelectedRow();
        if (fila >= 0) {
            String id = modeloProductos.getValueAt(fila, 0).toString();
            String nombre = modeloProductos.getValueAt(fila, 1).toString();
            double precio = Double.parseDouble(modeloProductos.getValueAt(fila, 2).toString());

            String input = JOptionPane.showInputDialog(this, "Cantidad:");
            if (input != null && !input.isEmpty()) {
                try {
                    int cantidad = Integer.parseInt(input);
                    carrito.add(new ItemVenta(id, nombre, cantidad, precio));
                    modeloCarrito.addRow(new Object[]{id, nombre, cantidad, precio});
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Cantidad inválida.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Selecciona un producto.");
        }
    }

    private void abrirVentanaCobro() {
        if (carrito.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El carrito está vacío.");
            return;
        }

        this.setVisible(false);
        new VentanaCobro(conexion, carrito, this).setVisible(true);
    }

    // Clase interna para fondo
    class PanelConFondo extends JPanel {
        private Image fondo;

        public PanelConFondo(String ruta) {
            this.fondo = new ImageIcon(getClass().getResource(ruta)).getImage();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(fondo, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
