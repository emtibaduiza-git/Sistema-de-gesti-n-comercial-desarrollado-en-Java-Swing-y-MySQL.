package ComputoSAS;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class VentanaInventario extends JFrame {
    private JTable tablaInventario, tablaBajos, tablaHistorial;
    private DefaultTableModel modeloInventario, modeloBajos, modeloHistorial;
    private JFrame ventanaPrincipal;

    public VentanaInventario(Connection conexion, JFrame ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
        setTitle("Inventario de Productos");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        PanelConFondo fondo = new PanelConFondo("/imagenes/fondo.jpg");
        fondo.setLayout(new BorderLayout());
        setContentPane(fondo);

        // Logo
        ImageIcon iconoOriginal = new ImageIcon(getClass().getResource("/imagenes/logo.png"));
        Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(300, 150, Image.SCALE_SMOOTH);
        JLabel lblLogo = new JLabel(new ImageIcon(imagenEscalada));
        lblLogo.setHorizontalAlignment(JLabel.CENTER);
        fondo.add(lblLogo, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        modeloInventario = new DefaultTableModel(new String[]{"ID", "Nombre", "Cantidad", "Precio", "Total"}, 0);
        modeloBajos = new DefaultTableModel(new String[]{"ID", "Nombre", "Cantidad"}, 0);
        modeloHistorial = new DefaultTableModel(new String[]{"Producto", "Tipo", "Cantidad", "Fecha", "Descripción"}, 0);

        tablaInventario = new JTable(modeloInventario);
        tablaBajos = new JTable(modeloBajos);
        tablaHistorial = new JTable(modeloHistorial);

        tabs.add("Inventario", new JScrollPane(tablaInventario));
        tabs.add("Productos Bajos", new JScrollPane(tablaBajos));
        tabs.add("Historial", new JScrollPane(tablaHistorial));

        fondo.add(tabs, BorderLayout.CENTER);

        // Panel de movimiento
        JPanel panelEntrega = new JPanel(new GridLayout(3, 5, 10, 10));
        panelEntrega.setOpaque(false);

        JTextField tfId = new JTextField();
        JTextField tfNombre = new JTextField();
        JTextField tfPrecio = new JTextField();
        JTextField tfCantidad = new JTextField();
        JTextField tfDescripcion = new JTextField();
        JLabel lblTotal = new JLabel();

        JButton btnEntrega = new JButton("Registrar Entrega");
        JButton btnRetiro = new JButton("Registrar Retiro");

        panelEntrega.add(new JLabel("ID Producto:")); panelEntrega.add(tfId);
        panelEntrega.add(new JLabel("Nombre (si nuevo):")); panelEntrega.add(tfNombre); panelEntrega.add(btnEntrega);
        panelEntrega.add(new JLabel("Precio (si nuevo):")); panelEntrega.add(tfPrecio);
        panelEntrega.add(new JLabel("Cantidad:")); panelEntrega.add(tfCantidad); panelEntrega.add(btnRetiro);
        panelEntrega.add(new JLabel("Descripción:")); panelEntrega.add(tfDescripcion); panelEntrega.add(lblTotal);

        fondo.add(panelEntrega, BorderLayout.SOUTH);

        // Botón volver
        JButton btnVolver = new JButton("Volver");
        btnVolver.addActionListener(e -> {
            this.dispose();
            ventanaPrincipal.setVisible(true);
        });
        JPanel panelVolver = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelVolver.setOpaque(false);
        panelVolver.add(btnVolver);
        fondo.add(panelVolver, BorderLayout.PAGE_START);

        // Acciones
        btnEntrega.addActionListener(e -> registrarMovimiento(tfId, tfNombre, tfPrecio, tfCantidad, tfDescripcion, lblTotal, "Entrada"));
        btnRetiro.addActionListener(e -> registrarMovimiento(tfId, tfNombre, tfPrecio, tfCantidad, tfDescripcion, lblTotal, "Salida"));

        cargarInventario();
        cargarProductosBajos();
        cargarHistorial();
        actualizarTotal(lblTotal);
    }

    private void registrarMovimiento(JTextField tfId, JTextField tfNombre, JTextField tfPrecio, JTextField tfCantidad, JTextField tfDescripcion, JLabel lblTotal, String tipo) {
        try {
            String id = tfId.getText().trim();
            String nombre = tfNombre.getText().trim();
            double precio = tfPrecio.getText().isEmpty() ? 0 : Double.parseDouble(tfPrecio.getText().trim());
            int cantidad = Integer.parseInt(tfCantidad.getText().trim());
            String descripcion = tfDescripcion.getText().trim();

            Connection conn = ConexionMySQL.conectar();
            if (conn == null) throw new Exception("No hay conexión a la base de datos");

            // Verificar si el producto existe
            PreparedStatement checkStmt = conn.prepareStatement("SELECT COUNT(*) FROM productos WHERE id = ?");
            checkStmt.setString(1, id);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            boolean existe = rs.getInt(1) > 0;

            if (!existe) {
                PreparedStatement insert = conn.prepareStatement("INSERT INTO productos (id, nombre, descripcion, cantidad, precio, proveedor) VALUES (?, ?, '', ?, ?, '')");
                insert.setString(1, id);
                insert.setString(2, nombre);
                insert.setInt(3, tipo.equals("Entrada") ? cantidad : 0);
                insert.setDouble(4, precio);
                insert.executeUpdate();
            } else {
                String sql = tipo.equals("Entrada") ?
                        "UPDATE productos SET cantidad = cantidad + ? WHERE id = ?" :
                        "UPDATE productos SET cantidad = GREATEST(cantidad - ?, 0) WHERE id = ?";
                PreparedStatement update = conn.prepareStatement(sql);
                update.setInt(1, cantidad);
                update.setString(2, id);
                update.executeUpdate();
            }

            // Registrar movimiento
            PreparedStatement movStmt = conn.prepareStatement("INSERT INTO movimientos_inventario (id_producto, tipo_movimiento, cantidad, fecha, descripcion) VALUES (?, ?, ?, NOW(), ?)");
            movStmt.setString(1, id);
            movStmt.setString(2, tipo);
            movStmt.setInt(3, cantidad);
            movStmt.setString(4, descripcion);
            movStmt.executeUpdate();

            conn.close();
            cargarInventario();
            cargarProductosBajos();
            cargarHistorial();
            actualizarTotal(lblTotal);

            tfId.setText(""); tfNombre.setText(""); tfPrecio.setText(""); tfCantidad.setText(""); tfDescripcion.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al registrar movimiento: " + e.getMessage());
        }
    }

    private void cargarInventario() {
        modeloInventario.setRowCount(0);
        try (Connection conn = ConexionMySQL.conectar(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT * FROM productos")) {
            while (rs.next()) {
                String id = rs.getString("id");
                String nombre = rs.getString("nombre");
                int cantidad = rs.getInt("cantidad");
                double precio = rs.getDouble("precio");
                modeloInventario.addRow(new Object[]{id, nombre, cantidad, precio, cantidad * precio});
            }
        } catch (Exception e) {
            System.out.println("Error al cargar inventario: " + e.getMessage());
        }
    }

    private void cargarProductosBajos() {
        modeloBajos.setRowCount(0);
        try (Connection conn = ConexionMySQL.conectar(); PreparedStatement stmt = conn.prepareStatement("SELECT * FROM productos WHERE cantidad <= 10")) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                modeloBajos.addRow(new Object[]{rs.getString("id"), rs.getString("nombre"), rs.getInt("cantidad")});
            }
        } catch (Exception e) {
            System.out.println("Error al cargar productos bajos: " + e.getMessage());
        }
    }

    private void cargarHistorial() {
        modeloHistorial.setRowCount(0);
        try (Connection conn = ConexionMySQL.conectar(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT * FROM movimientos_inventario ORDER BY fecha DESC")) {
            while (rs.next()) {
                modeloHistorial.addRow(new Object[]{rs.getString("id_producto"), rs.getString("tipo_movimiento"), rs.getInt("cantidad"), rs.getTimestamp("fecha"), rs.getString("descripcion")});
            }
        } catch (Exception e) {
            System.out.println("Error al cargar historial: " + e.getMessage());
        }
    }

    private void actualizarTotal(JLabel lblTotal) {
        double total = 0;
        for (int i = 0; i < modeloInventario.getRowCount(); i++) {
            total += (double) modeloInventario.getValueAt(i, 4);
        }
        lblTotal.setText("Total del Inventario: $" + total);
    }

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
