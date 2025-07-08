package ComputoSAS;

import Auxiliar.ItemVenta;
import Estilo.DiseñoEstilo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class VentanaCobro extends JFrame {
    private final Connection conexion;
    private final ArrayList<ItemVenta> carrito;
    private final JFrame ventanaAnterior;

    private JComboBox<String> cbClientes;
    private JComboBox<String> cbEstado;
    private JComboBox<String> cbFormaPago;
    private JTable tablaResumen;
    private DefaultTableModel modeloResumen;
    private JLabel lblTotal;

    private final Map<String, Integer> mapaClientes = new HashMap<>();
    private double total = 0;

    public VentanaCobro(Connection conexion, ArrayList<ItemVenta> carrito, JFrame ventanaAnterior) {
        this.conexion = conexion;
        this.carrito = carrito;
        this.ventanaAnterior = ventanaAnterior;

        setTitle("Cobro de Venta - Computo.SAS");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel fondo = DiseñoEstilo.establecerFondoYLlogo(this, "/imagenes/fondo.jpg", "/imagenes/logo.png");
        fondo.setLayout(new BorderLayout());
        setContentPane(fondo);

        fondo.add(crearPanelSuperior(), BorderLayout.NORTH);
        fondo.add(crearPanelCentro(), BorderLayout.CENTER);
        fondo.add(crearPanelInferior(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder("Datos de la Venta"));
        panel.setPreferredSize(new Dimension(600, 150));

        cbClientes = new JComboBox<>();
        cbEstado = new JComboBox<>(new String[]{"Entregada", "Pendiente"});
        cbFormaPago = new JComboBox<>(new String[]{"Efectivo", "Tarjeta", "Transferencia"});

        cargarClientes();

        panel.add(new JLabel("Cliente:"));
        panel.add(cbClientes);
        panel.add(new JLabel("Estado:"));
        panel.add(cbEstado);
        panel.add(new JLabel("Forma de Pago:"));
        panel.add(cbFormaPago);

        return panel;
    }

    private JScrollPane crearPanelCentro() {
        modeloResumen = new DefaultTableModel(new String[]{"ID", "Nombre", "Cantidad", "Precio", "Subtotal"}, 0);
        tablaResumen = new JTable(modeloResumen);

        for (ItemVenta item : carrito) {
            double subtotal = item.getCantidad() * item.getPrecio();
            total += subtotal;
            modeloResumen.addRow(new Object[]{
                    item.getIdProducto(),
                    item.getNombre(),
                    item.getCantidad(),
                    item.getPrecio(),
                    subtotal
            });
        }

        return new JScrollPane(tablaResumen);
    }

    private JPanel crearPanelInferior() {
        lblTotal = new JLabel("Total: $" + total);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));

        JButton btnConfirmar = new JButton("Confirmar Venta");
        btnConfirmar.setPreferredSize(new Dimension(180, 40));
        btnConfirmar.addActionListener(e -> confirmarVenta());

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel panelTotal = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTotal.setOpaque(false);
        panelTotal.add(lblTotal);

        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBoton.setOpaque(false);
        panelBoton.add(btnConfirmar);

        panel.add(panelTotal, BorderLayout.WEST);
        panel.add(panelBoton, BorderLayout.EAST);

        return panel;
    }

    private void cargarClientes() {
        String sql = "SELECT idCliente, nombre FROM clientes";
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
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
        String estadoSeleccionado = (String) cbEstado.getSelectedItem();
        String formaPago = (String) cbFormaPago.getSelectedItem();
        LocalDateTime fecha = LocalDateTime.now();

        if (idCliente == null) {
            JOptionPane.showMessageDialog(this, "Cliente inválido.");
            return;
        }

        try {
            // Insertar venta
            String sqlVenta = "INSERT INTO ventas (idCliente, fecha, estado, formaPago, total) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement psVenta = conexion.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS);
            psVenta.setInt(1, idCliente);
            psVenta.setTimestamp(2, Timestamp.valueOf(fecha));
            psVenta.setString(3, estadoSeleccionado);
            psVenta.setString(4, formaPago);
            psVenta.setDouble(5, total);
            psVenta.executeUpdate();

            ResultSet generatedKeys = psVenta.getGeneratedKeys();
            int idVenta = 0;
            if (generatedKeys.next()) idVenta = generatedKeys.getInt(1);

            String sqlDetalle = "INSERT INTO detalle_venta (idVenta, idProducto, cantidad, precioUnitario, subtotal) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement psDetalle = conexion.prepareStatement(sqlDetalle);

            boolean hayFaltantes = false;

            for (ItemVenta item : carrito) {
                int stock = obtenerStock(item.getIdProducto());
                double subtotal = item.getCantidad() * item.getPrecio();

                if (stock < item.getCantidad()) {
                    registrarSolicitudProveedor(item);
                    hayFaltantes = true;
                }

                psDetalle.setInt(1, idVenta);
                psDetalle.setString(2, item.getIdProducto());
                psDetalle.setInt(3, item.getCantidad());
                psDetalle.setDouble(4, item.getPrecio());
                psDetalle.setDouble(5, subtotal);
                psDetalle.addBatch();

                if (stock >= item.getCantidad()) {
                    descontarStock(item);
                    registrarMovimientoInventario(item, fecha);
                }
            }

            psDetalle.executeBatch();

            // Actualizar estado si hubo faltantes
            if (hayFaltantes && !estadoSeleccionado.equals("Pendiente")) {
                PreparedStatement psUpdate = conexion.prepareStatement("UPDATE ventas SET estado = 'Pendiente' WHERE idVenta = ?");
                psUpdate.setInt(1, idVenta);
                psUpdate.executeUpdate();
            }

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
            if (rs.next()) return rs.getInt("cantidad");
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
        String sql = "INSERT INTO movimientos_inventario (id_producto, tipo_movimiento, cantidad, fecha, descripcion) VALUES (?, 'Solicitud', ?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, item.getIdProducto());
            ps.setInt(2, item.getCantidad());
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(4, "Pedido automático por falta de stock en venta");
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al registrar solicitud al proveedor: " + e.getMessage());
        }
    }
}

