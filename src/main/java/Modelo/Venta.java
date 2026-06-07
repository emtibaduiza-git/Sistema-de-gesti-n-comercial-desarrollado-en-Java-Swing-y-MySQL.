package Modelo;

import Auxiliar.ItemVenta;

import java.time.LocalDateTime;
import java.util.List;

public class Venta {
    private String folio;
    private LocalDateTime fecha;
    private List<ItemVenta> productos;
    private double total;
    private boolean pendiente;

    public Venta(String folio, LocalDateTime fecha, List<ItemVenta> productos, boolean pendiente) {
        this.folio = folio;
        this.fecha = fecha;
        this.productos = productos;
        this.total = calcularTotal();
        this.pendiente = pendiente;
    }

    public String getFolio() { return folio; }
    public LocalDateTime getFecha() { return fecha; }
    public List<ItemVenta> getProductos() { return productos; }
    public double getTotal() { return total; }
    public boolean isPendiente() { return pendiente; }

    public void setPendiente(boolean pendiente) {
        this.pendiente = pendiente;
    }

    private double calcularTotal() {
        return productos.stream().mapToDouble(i -> i.getPrecio() * i.getCantidad()).sum();
    }
}
