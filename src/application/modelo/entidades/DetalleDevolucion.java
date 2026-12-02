package application.modelo.entidades;

public class DetalleDevolucion extends EntidadBase {
    private int idDevolucion;
    private int idProducto;
    private String codigoProducto;
    private String nombreProducto;
    private int cantidadVendida;
    private int cantidadDevuelta;
    private double precioUnitario;
    private boolean reingresaStock;

    public DetalleDevolucion() { 
    	super(); 
    }

    public DetalleDevolucion(int idProducto, String codigoProducto, String nombreProducto, int cantidadVendida, double precioUnitario) {
        super();
        this.idProducto = idProducto;
        this.codigoProducto = codigoProducto;
        this.nombreProducto = nombreProducto;
        this.cantidadVendida = cantidadVendida;
        this.cantidadDevuelta = 0;
        this.precioUnitario = precioUnitario;
        this.reingresaStock = true;
    }

    @Override
    public String obtenerResumen() {
        return cantidadDevuelta + "x " + nombreProducto + (reingresaStock ? " (Reingresa)" : " (Merma)");
    }

    public double getMontoLinea() {
        return cantidadDevuelta * precioUnitario;
    }

    public int getIdDevolucion() { 
    	return idDevolucion; 
    }
    public void setIdDevolucion(int idDevolucion) { 
    	this.idDevolucion = idDevolucion; 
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

    public int getCantidadVendida() { 
    	return cantidadVendida; 
    }
    public void setCantidadVendida(int cantidadVendida) { 
    	this.cantidadVendida = cantidadVendida; 
    }

    public int getCantidadDevuelta() { 
    	return cantidadDevuelta; 
    }
    public void setCantidadDevuelta(int cantidadDevuelta) { 
    	this.cantidadDevuelta = cantidadDevuelta; 
    }

    public double getPrecioUnitario() { 
    	return precioUnitario; 
    }
    public void setPrecioUnitario(double precioUnitario) { 
    	this.precioUnitario = precioUnitario; 
    }

    public boolean isReingresaStock() {
    	return reingresaStock; 
    }
    public void setReingresaStock(boolean reingresaStock) { 
    	this.reingresaStock = reingresaStock; 
    }
}