package ComputoSAS;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class VentanaCobro extends JFrame {
    private Connection conexion;
    private ArrayList<ItemVenta> carrito;
    private JFrame ventanaAnterior;
    private JComboBox<String> cbClientes;
    private JComboBox<String> cbEstado;
    private JComboBox<String> cbFormaPago;
    private JTable tablaResumen;
    private DefaultTableModel modeloResumen;
    private JLabel lblTotal;
    private Map<String, Integer> mapaClientes = new HashMap<>();
    private double total = 0;

    public VentanaCobro(Connection conexion, ArrayList<ItemVenta> carrito, JFrame ventanaAnterior) {
        this.conexion = conexion;
        this.carrito = carrito;
        this.ventanaAnterior = ventanaAnterior;

        setTitle("Cobro de Venta");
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

        // Resumen del carrito
        modeloResumen = new DefaultTableModel(new String[]{"ID", "Nombre", "Cantidad", "Precio", "Subtotal"}, 0);
        tablaResumen = new JTable(modeloResumen);

        for (ItemVenta item : carrito) {
            double subtotal = item.getCantidad() * item.getPrecio();
            total += subtotal;
            modeloResumen.addRow(new Object[]{item.getIdProducto(), item.getNombre(), item.getCantidad(), item.getPrecio(), subtotal});
        }

        lblTotal = new JLabel("Total: $" + total);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
        JPanel panelTotal = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelTotal.setOpaque(false);
        panelTotal.add(lblTotal);

        fondo.add(new JScrollPane(tablaResumen), BorderLayout.CENTER);
        fondo.add(panelTotal, BorderLayout.SOUTH);

        // Panel superior con selección de cliente, estado y forma de pago
        JPanel panelSuperior = new JPanel(new GridLayout(3, 2, 10, 10));
        panelSuperior.setBorder(BorderFactory.createTitledBorder("Datos de la Venta"));
        panelSuperior.setOpaque(false);

        cbClientes = new JComboBox<>();
        cbEstado = new JComboBox<>(new String[]{"Entregada", "Pendiente"});
        cbFormaPago = new JComboBox<>(new String[]{"Efectivo", "Tarjeta", "Transferencia"});

        cargarClientes();

        panelSuperior.add(new JLabel("Cliente:"));
        panelSuperior.add(cbClientes);
        panelSuperior.add(new JLabel("Estado:"));
        panelSuperior.add(cbEstado);
        panelSuperior.add(new JLabel("Forma de Pago:"));
        panelSuperior.add(cbFormaPago);

        fondo.add(panelSuperior, BorderLayout.NORTH);

        // Botón confirmar
        JButton btnConfirmar = new JButton("Confirmar Venta");
        btnConfirmar.addActionListener(e -> confirmarVenta());
        JPanel panelBoton = new JPanel();
        panelBoton.setOpaque(false);
        panelBoton.add(btnConfirmar);
        fondo.add(panelBoton, BorderLayout.EAST);
    }

    private void cargarClientes() {
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT idCliente, nombre FROM clientes")) {
            while (rs.next()) {
                int id = rs.getInt("idCliente");
                String nombre = rs.getString("nombre");
                mapaClientes.put(nombre, id);
                cbClientes.addItem(nombre);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar clientes: " + e.getMessage());
        }
    }

    private void confirmarVenta() {
        String nombreCliente = (String) cbClientes.getSelectedItem();
        Integer idCliente = mapaClientes.get(nombreCliente);
        String estado = (String) cbEstado.getSelectedItem();
        String formaPago = (String) cbFormaPago.getSelectedItem();
        LocalDateTime fecha = LocalDateTime.now();

        if (idCliente == null) {
            JOptionPane.showMessageDialog(this, "Cliente inválido.");
            return;
        }

        try {
            String sqlVenta = "INSERT INTO ventas (idCliente, fecha, estado, formaPago, total) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement psVenta = conexion.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS);
            psVenta.setInt(1, idCliente);
            psVenta.setTimestamp(2, Timestamp.valueOf(fecha));
            psVenta.setString(3, estado);
            psVenta.setString(4, formaPago);
            psVenta.setDouble(5, total);
            psVenta.executeUpdate();

            ResultSet generatedKeys = psVenta.getGeneratedKeys();
            int idVenta = 0;
            if (generatedKeys.next()) {
                idVenta = generatedKeys.getInt(1);
            }

            String sqlDetalle = "INSERT INTO detalle_venta (idVenta, idProducto, cantidad, precioUnitario, subtotal) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement psDetalle = conexion.prepareStatement(sqlDetalle);

            for (ItemVenta item : carrito) {
                int stockDisponible = obtenerStock(item.getIdProducto());
                if (stockDisponible < item.getCantidad()) {
                    // Stock insuficiente: registrar solicitud a proveedor y marcar venta como pendiente
                    registrarSolicitudProveedor(item);
                    estado = "Pendiente";
                }

                double subtotal = item.getCantidad() * item.getPrecio();
                psDetalle.setInt(1, idVenta);
                psDetalle.setString(2, item.getIdProducto());
                psDetalle.setInt(3, item.getCantidad());
                psDetalle.setDouble(4, item.getPrecio());
                psDetalle.setDouble(5, subtotal);
                psDetalle.addBatch();

                if (stockDisponible >= item.getCantidad()) {
                    descontarStock(item);
                    registrarMovimientoInventario(item, fecha);
                }
            }

            psDetalle.executeBatch();

            JOptionPane.showMessageDialog(this, "Venta registrada con éxito.");
            this.dispose();
            ventanaAnterior.setVisible(true);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al registrar venta: " + e.getMessage());
        }
    }

    private int obtenerStock(String idProducto) {
        String sql = "SELECT cantidad FROM productos WHERE id = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, idProducto);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("cantidad");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al obtener stock: " + e.getMessage());
        }
        return 0;
    }

    private void descontarStock(ItemVenta item) {
        String sql = "UPDATE productos SET cantidad = cantidad - ? WHERE id = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, item.getCantidad());
            ps.setString(2, item.getIdProducto());
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al descontar stock: " + e.getMessage());
        }
    }

    private void registrarMovimientoInventario(ItemVenta item, LocalDateTime fecha) {
        String sql = "INSERT INTO movimientos_inventario (id_producto, tipo_movimiento, cantidad, fecha, descripcion) VALUES (?, 'Salida', ?, ?, 'Venta realizada')";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, item.getIdProducto());
            ps.setInt(2, item.getCantidad());
            ps.setTimestamp(3, Timestamp.valueOf(fecha));
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al registrar movimiento: " + e.getMessage());
        }
    }

    private void registrarSolicitudProveedor(ItemVenta item) {
        try {
            String sql = "INSERT INTO movimientos_inventario (id_producto, tipo_movimiento, cantidad, fecha, descripcion) VALUES (?, 'Solicitud', ?, ?, ?)";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setString(1, item.getIdProducto());
            ps.setInt(2, item.getCantidad());
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(4, "Pedido automático por falta de stock en venta");
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al registrar solicitud al proveedor: " + e.getMessage());
        }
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
