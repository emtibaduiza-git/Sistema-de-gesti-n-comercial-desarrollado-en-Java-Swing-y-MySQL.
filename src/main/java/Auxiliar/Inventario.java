package Auxiliar;

import Dao.ProductoDAO;
import Modelo.Producto;
import Modelo.MovimientoInventario;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

public class Inventario {
    private List<Producto> productos = new ArrayList<>();
    private List<MovimientoInventario> historial = new ArrayList<>();

    private ProductoDAO productoDAO;

    public Inventario(Connection conexion) {
        this.productoDAO = new ProductoDAO(conexion);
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
            // Producto nuevo genérico
            producto = new Producto(movimiento.getIdProducto(), "Producto nuevo", "Sin descripción", 0, 0, "Proveedor desconocido");
            productos.add(producto);
            productoDAO.insertar(producto); // Nuevo producto
        }

        if (movimiento.getTipoMovimiento().equalsIgnoreCase("Entrada")) {
            producto.setCantidad(producto.getCantidad() + movimiento.getCantidad());
        } else if (movimiento.getTipoMovimiento().equalsIgnoreCase("Salida")) {
            producto.setCantidad(producto.getCantidad() - movimiento.getCantidad());
        }

        productoDAO.actualizarCantidad(producto.getIdProducto(), producto.getCantidad());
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
        return buscarProducto(idProducto) != null;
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
        productos = productoDAO.obtenerTodos();
    }

    public void agregarProducto(Producto p) {
        productos.add(p);
        productoDAO.insertar(p);
    }
}

