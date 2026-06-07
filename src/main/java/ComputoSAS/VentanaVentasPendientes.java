package ComputoSAS;

import Estilo.DiseñoEstilo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class VentanaVentasPendientes extends JFrame {

    private final Connection conexion;

    private JTable tablaVentas;
    private JTable tablaDetalles;

    private DefaultTableModel modeloVentas;
    private DefaultTableModel modeloDetalles;

    public VentanaVentasPendientes(Connection conexion) {
        this.conexion = conexion;

        setTitle("Ventas Pendientes - Computo.SAS");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel fondo = DiseñoEstilo.establecerFondoYLlogo(
                this,
                "/imagenes/fondo.jpg",
                "/imagenes/logo.png"
        );

        fondo.setLayout(new BorderLayout());
        setContentPane(fondo);

        modeloVentas = new DefaultTableModel(
                new String[]{"ID", "Cliente", "Fecha", "Total", "Forma de Pago"},
                0
        );

        tablaVentas = new JTable(modeloVentas);

        modeloDetalles = new DefaultTableModel(
                new String[]{"Producto", "Cantidad", "Precio", "Subtotal"},
                0
        );

        tablaDetalles = new JTable(modeloDetalles);

        JScrollPane scrollVentas = new JScrollPane(tablaVentas);
        JScrollPane scrollDetalles = new JScrollPane(tablaDetalles);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                scrollVentas,
                scrollDetalles
        );

        splitPane.setDividerLocation(300);

        fondo.add(splitPane, BorderLayout.CENTER);

        JButton btnEntregar = new JButton("Marcar como Entregada");
        JButton btnVolver = new JButton("Volver");

        JPanel panelBotones = new JPanel(new FlowLayout());
        panelBotones.setOpaque(false);

        panelBotones.add(btnEntregar);
        panelBotones.add(btnVolver);

        fondo.add(panelBotones, BorderLayout.SOUTH);

        btnVolver.addActionListener(e -> dispose());

        btnEntregar.addActionListener(e -> marcarComoEntregada());

        tablaVentas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarDetalleVenta();
            }
        });

        cargarVentasPendientes();
    }

    private void cargarVentasPendientes() {

        modeloVentas.setRowCount(0);

        String sql = """
                SELECT id, idCliente, fecha, total, formaPago
                FROM ventas
                WHERE LOWER(estado) = 'pendiente'
                ORDER BY fecha DESC
                """;

        try (
                PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                modeloVentas.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getInt("idCliente"),
                        rs.getTimestamp("fecha"),
                        rs.getDouble("total"),
                        rs.getString("formaPago")
                });

            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al cargar ventas: " + e.getMessage()
            );

        }
    }

    private void cargarDetalleVenta() {

        modeloDetalles.setRowCount(0);

        int fila = tablaVentas.getSelectedRow();

        if (fila == -1) {
            return;
        }

        int idVenta = (int) modeloVentas.getValueAt(fila, 0);

        String sql = """
                SELECT p.nombre,
                       d.cantidad,
                       d.precioUnitario,
                       d.subtotal
                FROM detalle_venta d
                JOIN productos p
                    ON d.idProducto = p.id
                WHERE d.idVenta = ?
                """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idVenta);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                modeloDetalles.addRow(new Object[]{
                        rs.getString("nombre"),
                        rs.getInt("cantidad"),
                        rs.getDouble("precioUnitario"),
                        rs.getDouble("subtotal")
                });

            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al cargar detalles: " + e.getMessage()
            );

        }
    }

    private void marcarComoEntregada() {

        int fila = tablaVentas.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una venta.");
            return;
        }

        int idVenta = (int) modeloVentas.getValueAt(fila, 0);

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Marcar esta venta como entregada?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try (PreparedStatement ps = conexion.prepareStatement(
                "UPDATE ventas SET estado = 'Entregada' WHERE id = ?"
        )) {

            ps.setInt(1, idVenta);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Venta marcada como entregada."
            );

            cargarVentasPendientes();
            modeloDetalles.setRowCount(0);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al actualizar venta: " + e.getMessage()
            );

        }
    }
}