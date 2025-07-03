package ComputoSAS;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

public class VentaDAO {

    private Connection conexion;

    public VentaDAO(Connection conexion) {
        this.conexion = conexion;
    }

    public boolean registrarVenta(Venta venta, int idCliente, String formaPago) {
        String sqlVenta = "INSERT INTO ventas (idCliente, fecha, estado, formaPago, total) VALUES (?, ?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO detalle_venta (idVenta, idProducto, cantidad, precioUnitario, subtotal) VALUES (?, ?, ?, ?, ?)";

        try {
            conexion.setAutoCommit(false);

            // Insertar venta
            PreparedStatement stmtVenta = conexion.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS);
            stmtVenta.setInt(1, idCliente);
            stmtVenta.setTimestamp(2, Timestamp.valueOf(venta.getFecha()));
            stmtVenta.setString(3, venta.isPendiente() ? "pendiente" : "entregada");
            stmtVenta.setString(4, formaPago);
            stmtVenta.setDouble(5, venta.getTotal());
            stmtVenta.executeUpdate();

            // Obtener ID de la venta recién insertada
            ResultSet generatedKeys = stmtVenta.getGeneratedKeys();
            int idVenta = -1;
            if (generatedKeys.next()) {
                idVenta = generatedKeys.getInt(1);
            }

            // Insertar detalles
            PreparedStatement stmtDetalle = conexion.prepareStatement(sqlDetalle);
            for (ItemVenta item : venta.getProductos()) {
                stmtDetalle.setInt(1, idVenta);
                stmtDetalle.setString(2, item.getIdProducto());
                stmtDetalle.setInt(3, item.getCantidad());
                stmtDetalle.setDouble(4, item.getPrecio());
                stmtDetalle.setDouble(5, item.getPrecio() * item.getCantidad());
                stmtDetalle.addBatch();
            }
            stmtDetalle.executeBatch();

            conexion.commit();
            return true;

        } catch (SQLException e) {
            try {
                conexion.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                conexion.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
