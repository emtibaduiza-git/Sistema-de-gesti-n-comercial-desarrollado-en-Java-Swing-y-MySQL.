package ComputoSAS;

public class Cliente {
    protected String NombreCliente;
    protected String Direccion;
    protected String Correo;
    protected String TipoCliente;
    protected String IdCliente;
    protected String Telefono;

    public Cliente(String nombreCliente, String direccion, String correo, String tipoCliente, String idCliente, String telefono) {
        this.NombreCliente = nombreCliente;
        this.Direccion = direccion;
        this.Correo = correo;
        this.TipoCliente = tipoCliente;
        this.IdCliente = idCliente;
        this.Telefono = telefono;
    }

    public String getNombreCliente() {
        return NombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.NombreCliente = nombreCliente;
    }

    public String getDireccion() {
        return Direccion;
    }

    public void setDireccion(String direccion) {
        this.Direccion = direccion;
    }

    public String getCorreo() {
        return Correo;
    }

    public void setCorreo(String correo) {
        this.Correo = correo;
    }

    public String getIdCliente() {
        return IdCliente;
    }

    public void setIdCliente(String idCliente) {
        this.IdCliente = idCliente;
    }

    public String getTelefono() {
        return Telefono;
    }

    public void setTelefono(String telefono) {
        this.Telefono = telefono;
    }

    public String getTipoCliente() {
        return TipoCliente;
    }

    public void setTipoCliente(String tipoCliente) {
        this.TipoCliente = tipoCliente;
    }
}
