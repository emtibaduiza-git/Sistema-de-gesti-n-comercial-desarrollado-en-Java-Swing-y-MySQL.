package Dao;

import Modelo.Producto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {
    private Connection conexion;

    public ProductoDAO(Connection conexion) {
        this.conexion = conexion;
    }

    // Método para obtener todos los productos
    public List<Producto> obtenerTodos() {
        List<Producto> productos = new ArrayList<>();
        String sql = "SELECT * FROM productos";
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                productos.add(construirProducto(rs));
            }
        } catch (SQLException e) {
            System.out.println("❌ Error al obtener productos: " + e.getMessage());
        }
        return productos;
    }

    // Método para insertar un producto (verifica duplicado)
    public boolean insertar(Producto p) {
        if (buscarPorId(p.getIdProducto()) != null) {
            System.out.println("⚠️ Producto con ID '" + p.getIdProducto() + "' ya existe.");
            return false;
        }

        String sql = "INSERT INTO productos (id, nombre, descripcion, cantidad, precio, proveedor) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, p.getIdProducto());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getDescripcion());
            ps.setInt(4, p.getCantidad());
            ps.setDouble(5, p.getPrecio());
            ps.setString(6, p.getProveedor());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("❌ Error al insertar producto [" + p.getIdProducto() + "]: " + e.getMessage());
            return false;
        }
    }

    // Método para actualizar un producto
    public boolean actualizar(Producto p) {
        String sql = "UPDATE productos SET nombre=?, descripcion=?, cantidad=?, precio=?, proveedor=? WHERE id=?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDescripcion());
            ps.setInt(3, p.getCantidad());
            ps.setDouble(4, p.getPrecio());
            ps.setString(5, p.getProveedor());
            ps.setString(6, p.getIdProducto());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("❌ Error al actualizar producto [" + p.getIdProducto() + "]: " + e.getMessage());
            return false;
        }
    }

    // Método para eliminar un producto por ID
    public boolean eliminar(String id) {
        String sql = "DELETE FROM productos WHERE id=?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("❌ Error al eliminar producto [" + id + "]: " + e.getMessage());
            return false;
        }
    }

    // Método para actualizar solo la cantidad del producto
    public boolean actualizarCantidad(String id, int nuevaCantidad) {
        String sql = "UPDATE productos SET cantidad = ? WHERE id = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, nuevaCantidad);
            ps.setString(2, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("❌ Error al actualizar cantidad del producto [" + id + "]: " + e.getMessage());
            return false;
        }
    }

    // Método para buscar un producto por ID
    public Producto buscarPorId(String id) {
        String sql = "SELECT * FROM productos WHERE id=?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construirProducto(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("❌ Error al buscar producto [" + id + "]: " + e.getMessage());
        }
        return null;
    }

    // 🔁 Método auxiliar para construir un objeto Producto desde ResultSet
    private Producto construirProducto(ResultSet rs) throws SQLException {
        return new Producto(
                rs.getString("id"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                rs.getInt("cantidad"),
                rs.getDouble("precio"),
                rs.getString("proveedor")
        );
    }
}

