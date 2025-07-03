package ComputoSAS;

public class ItemVenta {
    private String idProducto;
    private String nombre;
    private int cantidad;
    private double precio;

    public ItemVenta(String idProducto, String nombre, int cantidad, double precio) {
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.precio = precio;
    }

    public String getIdProducto() { return idProducto; }
    public String getNombre() { return nombre; }
    public int getCantidad() { return cantidad; }
    public double getPrecio() { return precio; }
}
