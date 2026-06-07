package Modelo;

public class Cliente {
    private String nombreCliente;
    private String direccion;
    private String correo;
    private String tipoCliente;
    private String idCliente;
    private String telefono;

    public Cliente(String nombreCliente, String direccion, String correo, String tipoCliente, String idCliente, String telefono) {
        this.nombreCliente = nombreCliente;
        this.direccion = direccion;
        this.correo = correo;
        this.tipoCliente = tipoCliente;
        this.idCliente = idCliente;
        this.telefono = telefono;
    }

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTipoCliente() { return tipoCliente; }
    public void setTipoCliente(String tipoCliente) { this.tipoCliente = tipoCliente; }

    public String getIdCliente() { return idCliente; }
    public void setIdCliente(String idCliente) { this.idCliente = idCliente; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
}

