package Dao;

import Modelo.DetalleVenta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetalleVentaDAO {
    private Connection conexion;

    public DetalleVentaDAO(Connection conexion) {
        this.conexion = conexion;
    }

    public boolean insertar(DetalleVenta detalle) {
        String sql = "INSERT INTO detalle_venta (idVenta, idProducto, cantidad, precioUnitario) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, detalle.getIdVenta());
            ps.setString(2, detalle.getIdProducto());
            ps.setInt(3, detalle.getCantidad());
            ps.setDouble(4, detalle.getPrecioUnitario());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al insertar detalle de venta: " + e.getMessage());
            return false;
        }
    }

    public List<DetalleVenta> obtenerPorVenta(int idVenta) {
        List<DetalleVenta> detalles = new ArrayList<>();
        String sql = "SELECT * FROM detalle_venta WHERE idVenta=?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                detalles.add(new DetalleVenta(
                        rs.getInt("idVenta"),
                        rs.getString("idProducto"),
                        rs.getInt("cantidad"),
                        rs.getDouble("precioUnitario")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener detalles: " + e.getMessage());
        }
        return detalles;
    }
}
