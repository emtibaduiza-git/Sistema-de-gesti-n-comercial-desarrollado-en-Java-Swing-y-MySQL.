package Dao;

import Modelo.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    private Connection conexion;

    public ClienteDAO(Connection conexion) {
        this.conexion = conexion;
    }

    public boolean insertar(Cliente c) {
        String sql = "INSERT INTO clientes(nombre, identificacion, tipo, direccion, correo, telefono) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, c.getNombreCliente());
            pstmt.setString(2, c.getIdCliente());
            pstmt.setString(3, c.getTipoCliente());
            pstmt.setString(4, c.getDireccion());
            pstmt.setString(5, c.getCorreo());
            pstmt.setString(6, c.getTelefono());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al insertar cliente: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizar(Cliente c) {
        String sql = "UPDATE clientes SET nombre=?, tipo=?, direccion=?, correo=?, telefono=? WHERE identificacion=?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, c.getNombreCliente());
            pstmt.setString(2, c.getTipoCliente());
            pstmt.setString(3, c.getDireccion());
            pstmt.setString(4, c.getCorreo());
            pstmt.setString(5, c.getTelefono());
            pstmt.setString(6, c.getIdCliente());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al actualizar cliente: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(String idCliente) {
        String sql = "DELETE FROM clientes WHERE identificacion=?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, idCliente);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al eliminar cliente: " + e.getMessage());
            return false;
        }
    }

    public List<Cliente> obtenerTodos() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes";
        try (Statement stmt = conexion.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Cliente c = new Cliente(
                        rs.getString("nombre"),
                        rs.getString("direccion"),
                        rs.getString("correo"),
                        rs.getString("tipo"),
                        rs.getString("identificacion"),
                        rs.getString("telefono")
                );
                lista.add(c);
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener clientes: " + e.getMessage());
        }
        return lista;
    }
}
