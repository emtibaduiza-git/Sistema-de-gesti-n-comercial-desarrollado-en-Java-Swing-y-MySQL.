package ComputoSAS;

import java.time.LocalDateTime;

public class MovimientoInventario {
    private String idProducto;
    private String tipoMovimiento; // Entrada, Salida, Ajuste
    private int cantidad;
    private LocalDateTime fecha;
    private String descripcion;

    public MovimientoInventario(String idProducto, String tipoMovimiento, int cantidad, LocalDateTime fecha, String descripcion) {
        this.idProducto = idProducto;
        this.tipoMovimiento = tipoMovimiento;
        this.cantidad = cantidad;
        this.fecha = fecha;
        this.descripcion = descripcion;
    }

    public String getIdProducto() {
        return idProducto;
    }

    public String getTipoMovimiento() {
        return tipoMovimiento;
    }

    public int getCantidad() {
        return cantidad;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
