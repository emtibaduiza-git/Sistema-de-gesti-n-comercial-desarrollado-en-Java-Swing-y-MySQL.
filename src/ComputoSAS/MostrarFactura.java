package ComputoSAS;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class MostrarFactura {
    private final JFrame parent;
    private final Connection conexion;
    private final int idVenta;

    public MostrarFactura(JFrame parent, Connection conexion, int idVenta) {
        this.parent = parent;
        this.conexion = conexion;
        this.idVenta = idVenta;
    }

    public void mostrar() {
        try {
            StringBuilder factura = new StringBuilder();

            // --- Cabecera de la factura ---
            String sqlCabecera = """
                        SELECT v.fecha, v.estado, v.formaPago, v.total, c.nombre 
                        FROM ventas v 
                        JOIN clientes c ON v.idCliente = c.idCliente 
                        WHERE v.idVenta = ?
                    """;

            try (PreparedStatement psCab = conexion.prepareStatement(sqlCabecera)) {
                psCab.setInt(1, idVenta);
                ResultSet rsCab = psCab.executeQuery();
                if (!rsCab.next()) return;

                String cliente = rsCab.getString("nombre");
                String estado = rsCab.getString("estado");
                String formaPago = rsCab.getString("formaPago");
                Timestamp fecha = rsCab.getTimestamp("fecha");
                double total = rsCab.getDouble("total");

                factura.append("        --- Computo.SAS ---\n\n");
                factura.append("Cliente: ").append(cliente).append("\n");
                factura.append("Fecha:   ").append(fecha).append("\n");
                factura.append("Estado:  ").append(estado).append("\n");
                factura.append("Pago:    ").append(formaPago).append("\n\n");
                factura.append(String.format("%-10s %-20s %-8s %-10s %-10s\n", "ID", "Producto", "Cant", "Precio", "Subtotal"));
                factura.append("------------------------------------------------------------\n");

                // --- Detalle de la factura ---
                String sqlDetalle = """
                            SELECT d.idProducto, p.nombre, d.cantidad, d.precioUnitario, d.subtotal 
                            FROM detalle_venta d 
                            JOIN productos p ON d.idProducto = p.id 
                            WHERE d.idVenta = ?
                        """;

                try (PreparedStatement psDet = conexion.prepareStatement(sqlDetalle)) {
                    psDet.setInt(1, idVenta);
                    ResultSet rsDet = psDet.executeQuery();

                    while (rsDet.next()) {
                        String idProd = rsDet.getString("idProducto");
                        String nombre = rsDet.getString("nombre");
                        int cantidad = rsDet.getInt("cantidad");
                        double precio = rsDet.getDouble("precioUnitario");
                        double sub = rsDet.getDouble("subtotal");

                        factura.append(String.format("%-10s %-20s %-8d %-10.2f %-10.2f\n",
                                idProd, nombre, cantidad, precio, sub));
                    }
                }

                factura.append("------------------------------------------------------------\n");
                factura.append(String.format("TOTAL: $%.2f", total));
            }

            // --- Mostrar en diálogo ---
            JTextArea area = new JTextArea(factura.toString());
            area.setFont(new Font("Monospaced", Font.PLAIN, 13));
            area.setEditable(false);

            JScrollPane scroll = new JScrollPane(area);
            scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JDialog dialogo = new JDialog(parent, "Factura de Venta #" + idVenta, true);
            dialogo.setSize(620, 450);
            dialogo.setLocationRelativeTo(parent);
            dialogo.setLayout(new BorderLayout());
            dialogo.add(scroll, BorderLayout.CENTER);
            dialogo.setVisible(true);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parent, "Error al mostrar factura: " + e.getMessage());
        }
    }
}

