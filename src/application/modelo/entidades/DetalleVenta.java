package application.modelo.entidades;

public class DetalleVenta extends EntidadBase {
    private int idVenta;
    private int idProducto;
    private String codigoProducto;
    private String nombreProducto;
    private int cantidad;
    private double precioUnitario;

    public DetalleVenta() { 
    	super(); 
    }

    public DetalleVenta(int idProducto, String codigoProducto, String nombreProducto, int cantidad, double precioUnitario) {
        super();
        this.idProducto = idProducto;
        this.codigoProducto = codigoProducto;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    @Override
    public String obtenerResumen() {
        return cantidad + "x " + nombreProducto;
    }

    public double getSubtotalLinea() {
        return cantidad * precioUnitario;
    }

    public int getIdVenta() { 
    	return idVenta; 
    }
    public void setIdVenta(int idVenta) { 
    	this.idVenta = idVenta; 
    }

    public int getIdProducto() { 
    	return idProducto; 
    }
    public void setIdProducto(int idProducto) { 
    	this.idProducto = idProducto;
    }

    public String getCodigoProducto() { 
    	return codigoProducto; 
    }
    public void setCodigoProducto(String codigoProducto) { 
    	this.codigoProducto = codigoProducto; 
    }

    public String getNombreProducto() { 
    	return nombreProducto; 
    }
    public void setNombreProducto(String nombreProducto) { 
    	this.nombreProducto = nombreProducto; 
    }

    public int getCantidad() { 
    	return cantidad; 
    }
    public void setCantidad(int cantidad) { 
    	this.cantidad = cantidad; 
    }

    public double getPrecioUnitario() { 
    	return precioUnitario; 
    }
    public void setPrecioUnitario(double precioUnitario) { 
    	this.precioUnitario = precioUnitario; 
    }
}