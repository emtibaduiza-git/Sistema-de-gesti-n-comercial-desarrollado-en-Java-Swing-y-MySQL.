package Dao;

import Modelo.MovimientoInventario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MovimientoInventarioDAO {
    private Connection conexion;

    public MovimientoInventarioDAO(Connection conexion) {
        this.conexion = conexion;
    }

    public boolean registrar(MovimientoInventario m) {
        String sql = "INSERT INTO movimientos_inventario (id_producto, tipo_movimiento, cantidad, fecha, descripcion) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, m.getIdProducto());
            ps.setString(2, m.getTipoMovimiento());
            ps.setInt(3, m.getCantidad());
            ps.setTimestamp(4, Timestamp.valueOf(m.getFecha())); // LocalDateTime → Timestamp
            ps.setString(5, m.getDescripcion());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al registrar movimiento: " + e.getMessage());
            return false;
        }
    }

    public List<MovimientoInventario> obtenerTodos() {
        List<MovimientoInventario> lista = new ArrayList<>();
        String sql = "SELECT * FROM movimientos_inventario ORDER BY fecha DESC";
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new MovimientoInventario(
                        rs.getString("id_producto"),
                        rs.getString("tipo_movimiento"),
                        rs.getInt("cantidad"),
                        rs.getTimestamp("fecha").toLocalDateTime(), // Timestamp → LocalDateTime
                        rs.getString("descripcion")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}
