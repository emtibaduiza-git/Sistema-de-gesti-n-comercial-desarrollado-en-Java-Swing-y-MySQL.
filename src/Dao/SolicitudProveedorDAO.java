package Dao;

import Modelo.SolicitudProveedor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SolicitudProveedorDAO {
    private Connection conexion;

    public SolicitudProveedorDAO(Connection conexion) {
        this.conexion = conexion;
    }

    public boolean insertar(SolicitudProveedor s) {
        String sql = "INSERT INTO solicitudes_proveedor (idSolicitud, idProveedor, idProducto, cantidad, fechaSolicitud, estado) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, s.getIdSolicitud());
            ps.setString(2, s.getIdProveedor());
            ps.setString(3, s.getIdProducto());
            ps.setInt(4, s.getCantidad());
            ps.setTimestamp(5, Timestamp.valueOf(s.getFechaSolicitud()));
            ps.setString(6, s.getEstado());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al insertar solicitud: " + e.getMessage());
            return false;
        }
    }

    public List<SolicitudProveedor> obtenerTodas() {
        List<SolicitudProveedor> lista = new ArrayList<>();
        String sql = "SELECT * FROM solicitudes_proveedor ORDER BY fechaSolicitud DESC";
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new SolicitudProveedor(
                        rs.getInt("idSolicitud"),
                        rs.getString("idProveedor"),
                        rs.getString("idProducto"),
                        rs.getInt("cantidad"),
                        rs.getTimestamp("fechaSolicitud").toLocalDateTime(),
                        rs.getString("estado")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}
