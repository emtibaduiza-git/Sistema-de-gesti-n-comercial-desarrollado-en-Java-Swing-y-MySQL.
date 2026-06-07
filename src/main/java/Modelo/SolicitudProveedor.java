package Modelo;

import java.time.LocalDateTime;

public class SolicitudProveedor {
    private int idSolicitud;
    private String idProveedor;
    private String idProducto;
    private int cantidad;
    private LocalDateTime fechaSolicitud;
    private String estado;

    public SolicitudProveedor(int idSolicitud, String idProveedor, String idProducto, int cantidad, LocalDateTime fechaSolicitud, String estado) {
        this.idSolicitud = idSolicitud;
        this.idProveedor = idProveedor;
        this.idProducto = idProducto;
        this.cantidad = cantidad;
        this.fechaSolicitud = fechaSolicitud;
        this.estado = estado;
    }

    // Getters y Setters

    public int getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(int idSolicitud) { this.idSolicitud = idSolicitud; }

    public String getIdProveedor() { return idProveedor; }
    public void setIdProveedor(String idProveedor) { this.idProveedor = idProveedor; }

    public String getIdProducto() { return idProducto; }
    public void setIdProducto(String idProducto) { this.idProducto = idProducto; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDateTime fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
