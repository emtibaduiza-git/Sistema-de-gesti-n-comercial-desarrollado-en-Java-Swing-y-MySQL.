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

            String sqlCabecera = """
                    SELECT fecha, estado, formaPago, total, idCliente
                    FROM ventas
                    WHERE id = ?
                    """;

            try (PreparedStatement ps = conexion.prepareStatement(sqlCabecera)) {

                ps.setInt(1, idVenta);

                ResultSet rs = ps.executeQuery();

                if (!rs.next()) {
                    JOptionPane.showMessageDialog(parent,
                            "No se encontró la venta.");
                    return;
                }

                factura.append("========== COMPUTO.SAS ==========\n\n");

                factura.append("Venta #: ")
                        .append(idVenta)
                        .append("\n");

                factura.append("Cliente ID: ")
                        .append(rs.getInt("idCliente"))
                        .append("\n");

                factura.append("Fecha: ")
                        .append(rs.getTimestamp("fecha"))
                        .append("\n");

                factura.append("Estado: ")
                        .append(rs.getString("estado"))
                        .append("\n");

                factura.append("Forma de Pago: ")
                        .append(rs.getString("formaPago"))
                        .append("\n\n");

                factura.append(String.format(
                        "%-10s %-20s %-8s %-10s %-10s\n",
                        "ID",
                        "Producto",
                        "Cant",
                        "Precio",
                        "Subtotal"));

                factura.append(
                        "------------------------------------------------------------\n");

                double total = rs.getDouble("total");

                String sqlDetalle = """
                        SELECT d.idProducto,
                               p.nombre,
                               d.cantidad,
                               d.precioUnitario,
                               d.subtotal
                        FROM detalle_venta d
                        JOIN productos p
                        ON d.idProducto = p.id
                        WHERE d.idVenta = ?
                        """;

                try (PreparedStatement psDetalle =
                             conexion.prepareStatement(sqlDetalle)) {

                    psDetalle.setInt(1, idVenta);

                    ResultSet rsDetalle = psDetalle.executeQuery();

                    while (rsDetalle.next()) {

                        factura.append(
                                String.format(
                                        "%-10s %-20s %-8d %-10.2f %-10.2f\n",
                                        rsDetalle.getString("idProducto"),
                                        rsDetalle.getString("nombre"),
                                        rsDetalle.getInt("cantidad"),
                                        rsDetalle.getDouble("precioUnitario"),
                                        rsDetalle.getDouble("subtotal")
                                )
                        );
                    }
                }

                factura.append(
                        "------------------------------------------------------------\n");

                factura.append(
                        String.format("TOTAL: $%.2f", total)
                );
            }

            JTextArea area = new JTextArea(factura.toString());

            area.setFont(
                    new Font("Monospaced", Font.PLAIN, 13)
            );

            area.setEditable(false);

            JScrollPane scroll = new JScrollPane(area);

            JDialog dialogo =
                    new JDialog(parent,
                            "Factura #" + idVenta,
                            true);

            dialogo.setSize(700, 500);
            dialogo.setLocationRelativeTo(parent);
            dialogo.add(scroll);
            dialogo.setVisible(true);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    parent,
                    "Error al mostrar factura:\n" + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}