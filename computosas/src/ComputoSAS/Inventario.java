package ComputoSAS;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Inventario {
    private List<Producto> productos = new ArrayList<>();
    private List<MovimientoInventario> historial = new ArrayList<>();

    public Inventario() {
        cargarDesdeBD();
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public List<MovimientoInventario> getHistorial() {
        return historial;
    }

    public void registrarMovimiento(MovimientoInventario movimiento) {
        Producto producto = buscarProducto(movimiento.getIdProducto());

        if (producto == null) {
            // Si no existe, lo agregamos como genérico
            producto = new Producto(movimiento.getIdProducto(), "Producto nuevo", "Sin descripción", 0, 0, "Proveedor desconocido");
            productos.add(producto);
            guardarProductoEnBD(producto);
        }

        if (movimiento.getTipoMovimiento().equalsIgnoreCase("Entrada")) {
            producto.setCantidad(producto.getCantidad() + movimiento.getCantidad());
        } else if (movimiento.getTipoMovimiento().equalsIgnoreCase("Salida")) {
            producto.setCantidad(producto.getCantidad() - movimiento.getCantidad());
        }

        actualizarProductoEnBD(producto);
        historial.add(movimiento);
    }

    public Producto buscarProducto(String id) {
        for (Producto p : productos) {
            if (p.getIdProducto().equalsIgnoreCase(id)) {
                return p;
            }
        }
        return null;
    }
    public boolean existeProducto(String idProducto) {
        for (Producto p : productos) {
            if (p.getIdProducto().equalsIgnoreCase(idProducto)) {
                return true;
            }
        }
        return false;
    }

    public List<Producto> getProductosBajos(int umbral) {
        List<Producto> bajos = new ArrayList<>();
        for (Producto p : productos) {
            if (p.getCantidad() <= umbral) {
                bajos.add(p);
            }
        }
        return bajos;
    }

    public double calcularValorTotal() {
        double total = 0;
        for (Producto p : productos) {
            total += p.getCantidad() * p.getPrecio();
        }
        return total;
    }

    private void cargarDesdeBD() {
        productos.clear();
        String sql = "SELECT * FROM productos";

        try (Connection conn = ConexionMySQL.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Producto p = new Producto(
                        rs.getString("id"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getInt("precio"),
                        rs.getInt("cantidad"),
                        rs.getString("proveedor")
                );
                productos.add(p);
            }

        } catch (Exception e) {
            System.out.println("Error al cargar productos: " + e.getMessage());
        }
    }

    private void guardarProductoEnBD(Producto p) {
        String sql = "INSERT INTO productos (id, nombre, descripcion, precio, cantidad, proveedor) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getIdProducto());
            pstmt.setString(2, p.getNombre());
            pstmt.setString(3, p.getDescripcion());
            pstmt.setDouble(4, p.getPrecio());
            pstmt.setInt(5, p.getCantidad());
            pstmt.setString(6, p.getProveedor());
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al guardar producto: " + e.getMessage());
        }
    }
    public void agregarProducto(Producto p) {
        productos.add(p);
        guardarProductoEnBD(p);
    }

    private void actualizarProductoEnBD(Producto p) {
        String sql = "UPDATE productos SET cantidad = ? WHERE id = ?";
        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, p.getCantidad());
            pstmt.setString(2, p.getIdProducto());
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al actualizar cantidad: " + e.getMessage());
        }
    }
}

