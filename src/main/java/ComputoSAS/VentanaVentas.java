package ComputoSAS;

import Auxiliar.ItemVenta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.util.ArrayList;

public class VentanaVentas extends JFrame {
    private final Connection conexion;
    private final VentanaPrincipal ventanaPrincipal;
    private final boolean esAdmin;

    private JTable tablaProductos;
    private JTable tablaCarrito;
    private final ArrayList<ItemVenta> carrito;
    private DefaultTableModel modeloCarrito;
    private DefaultTableModel modeloProductos;
    private JTextField tfBuscar;

    public VentanaVentas(Connection conexion, VentanaPrincipal ventanaPrincipal, boolean esAdmin) {
        this.conexion = conexion;
        this.ventanaPrincipal = ventanaPrincipal;
        this.esAdmin = esAdmin;
        this.carrito = new ArrayList<>();

        inicializarUI();
    }

    private void inicializarUI() {
        setTitle("Ventas - Computo.SAS");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel fondo = new PanelConFondo("/imagenes/fondo.jpg");
        fondo.setLayout(new BorderLayout());
        setContentPane(fondo);

        // Panel superior con logo y título
        JPanel panelTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        panelTop.setOpaque(false);

        ImageIcon iconoOriginal = new ImageIcon(getClass().getResource("/imagenes/logo.png"));
        Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(100, 60, Image.SCALE_SMOOTH);
        JLabel lblLogo = new JLabel(new ImageIcon(imagenEscalada));

        JLabel lblTitulo = new JLabel("Ventas - Computo.SAS");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 28));
        lblTitulo.setForeground(Color.WHITE);

        panelTop.add(lblLogo);
        panelTop.add(lblTitulo);

        fondo.add(panelTop, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Nueva Venta", crearPanelNuevaVenta());
        if (esAdmin) {
            tabs.add("Ventas Pendientes", crearPanelPendientes());
            tabs.add("Estado por Cliente", crearPanelEstadoClientes());
        }
        fondo.add(tabs, BorderLayout.CENTER);

        // Botón volver
        JButton btnVolver = new JButton("Volver al Menú");
        btnVolver.addActionListener(e -> {
            dispose();
            ventanaPrincipal.setVisible(true);
        });

        JPanel panelVolver = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelVolver.setOpaque(false);
        panelVolver.add(btnVolver);
        fondo.add(panelVolver, BorderLayout.SOUTH);
    }

    private JPanel crearPanelNuevaVenta() {
        JPanel panel = new JPanel(new BorderLayout());

        modeloProductos = new DefaultTableModel(new String[]{"ID", "Nombre", "Precio", "Descripción"}, 0);
        tablaProductos = new JTable(modeloProductos);

        // Panel de búsqueda
        JPanel panelBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBuscar.setOpaque(false);
        tfBuscar = new JTextField(20);
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> filtrarProductos());
        panelBuscar.add(new JLabel("Buscar Producto:"));
        panelBuscar.add(tfBuscar);
        panelBuscar.add(btnBuscar);

        JButton btnAgregar = new JButton("Agregar al Carrito");
        btnAgregar.addActionListener(e -> agregarAlCarrito());

        JPanel panelProductos = new JPanel(new BorderLayout());
        panelProductos.add(panelBuscar, BorderLayout.NORTH);
        panelProductos.add(new JScrollPane(tablaProductos), BorderLayout.CENTER);
        panelProductos.add(btnAgregar, BorderLayout.SOUTH);

        modeloCarrito = new DefaultTableModel(new String[]{"ID", "Nombre", "Cantidad", "Precio"}, 0);
        tablaCarrito = new JTable(modeloCarrito);
        JButton btnCobrar = new JButton("Proceder al Cobro");
        btnCobrar.addActionListener(e -> abrirVentanaCobro());

        JPanel panelCarrito = new JPanel(new BorderLayout());
        panelCarrito.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);
        panelCarrito.add(btnCobrar, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelProductos, panelCarrito);
        splitPane.setDividerLocation(550);
        panel.add(splitPane, BorderLayout.CENTER);

        cargarProductos();
        return panel;
    }

    private void filtrarProductos() {
        String texto = tfBuscar.getText().trim().toLowerCase();
        modeloProductos.setRowCount(0);

        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, nombre, precio, descripcion FROM productos")) {
            while (rs.next()) {
                String nombre = rs.getString("nombre").toLowerCase();
                if (nombre.contains(texto)) {
                    modeloProductos.addRow(new Object[]{
                            rs.getString("id"),
                            rs.getString("nombre"),
                            rs.getDouble("precio"),
                            rs.getString("descripcion")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al filtrar productos: " + e.getMessage());
        }
    }

    private JPanel crearPanelPendientes() {

        JPanel panel = new JPanel(new BorderLayout());

        DefaultTableModel modelo = new DefaultTableModel(
                new String[]{"ID Venta", "Cliente", "Fecha", "Total"}, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabla = new JTable(modelo);

        try (PreparedStatement ps = conexion.prepareStatement(
                "SELECT id, idCliente, fecha, total " +
                        "FROM ventas " +
                        "WHERE LOWER(estado)='pendiente'")) {

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getInt("idCliente"),
                        rs.getTimestamp("fecha"),
                        rs.getDouble("total")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar ventas pendientes: "
                            + e.getMessage());
        }

        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        return panel;
    }

    private void cargarProductos() {
        modeloProductos.setRowCount(0);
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
        } else {
            setVisible(false);
            new VentanaCobro(conexion, carrito, this).setVisible(true);
        }
    }

    private void mostrarFactura(int idVenta) {
        new MostrarFactura(this, conexion, idVenta).mostrar();
    }

    class PanelConFondo extends JPanel {

        private final Image fondo;
        public PanelConFondo(String ruta) {
            this.fondo = new ImageIcon(getClass().getResource(ruta)).getImage();
        }
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(fondo, 0, 0, getWidth(), getHeight(), this);
        }
    }
    private JPanel crearPanelEstadoClientes() {

        JPanel panel = new JPanel(new BorderLayout());

        DefaultTableModel modelo = new DefaultTableModel(
                new String[]{"ID Venta", "Cliente ID", "Fecha", "Estado", "Total"}, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabla = new JTable(modelo);

        JTextField tfBuscar = new JTextField(20);
        JButton btnBuscar = new JButton("Buscar");

        JPanel panelBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        panelBuscar.add(new JLabel("ID Cliente:"));
        panelBuscar.add(tfBuscar);
        panelBuscar.add(btnBuscar);

        btnBuscar.addActionListener(e -> {

            modelo.setRowCount(0);

            try (PreparedStatement ps = conexion.prepareStatement(
                    "SELECT id, idCliente, fecha, estado, total " +
                            "FROM ventas " +
                            "WHERE CAST(idCliente AS CHAR) LIKE ?")) {

                ps.setString(1, "%" + tfBuscar.getText().trim() + "%");

                ResultSet rs = ps.executeQuery();

                while (rs.next()) {

                    modelo.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getInt("idCliente"),
                            rs.getTimestamp("fecha"),
                            rs.getString("estado"),
                            rs.getDouble("total")
                    });
                }

            } catch (SQLException ex) {

                JOptionPane.showMessageDialog(this,
                        "Error al buscar ventas: "
                                + ex.getMessage());
            }
        });

        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 2) {

                    int fila = tabla.getSelectedRow();

                    if (fila >= 0) {

                        int idVenta =
                                (Integer) modelo.getValueAt(fila, 0);

                        mostrarFactura(idVenta);
                    }
                }
            }
        });

        panel.add(panelBuscar, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        return panel;
    }
}

