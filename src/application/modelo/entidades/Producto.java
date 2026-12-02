package application.modelo.entidades;

public class Producto extends EntidadBase {
    private String codigo;
    private int idSubcategoria;
    private String nombreSubcategoria; 
    private String nombreCategoria;    
    private String nombre;
    private String descripcion;
    private double precioVenta;
    private double costoProduccion;
    private int stockActual;
    private int stockMinimo;
    private boolean esTemporada;
    private String rutaImagen;

    public Producto() {
        super();
    }

    @Override
    public String obtenerResumen() {
        return String.format("[%s] %s - $%.2f (Stock: %d)", codigo, nombre, precioVenta, stockActual);
    }

    public boolean tieneStockBajo() {
        return stockActual <= stockMinimo;
    }

    // Getters y Setters
    public String getCodigo() {
    	return codigo;
    }
    public void setCodigo(String codigo) {
    	this.codigo = codigo;
    }

    public int getIdSubcategoria() {
    	return idSubcategoria;
    }
    public void setIdSubcategoria(int idSubcategoria) {
    	this.idSubcategoria = idSubcategoria;
    }

    public String getNombreSubcategoria() {
    	return nombreSubcategoria;
    }
    public void setNombreSubcategoria(String nombreSubcategoria) {
    	this.nombreSubcategoria = nombreSubcategoria;
    }

    public String getNombreCategoria() {
    	return nombreCategoria;
    }
    public void setNombreCategoria(String nombreCategoria) {
    	this.nombreCategoria = nombreCategoria;
    }

    public String getNombre() {
    	return nombre;
    }
    public void setNombre(String nombre) {
    	this.nombre = nombre;
    }

    public String getDescripcion() {
    	return descripcion;
    }
    public void setDescripcion(String descripcion) {
    	this.descripcion = descripcion;
    }

    public double getPrecioVenta() {
    	return precioVenta;
    }
    public void setPrecioVenta(double precioVenta) {
    	this.precioVenta = precioVenta;
    }

    public double getCostoProduccion() {
    	return costoProduccion;
    }
    public void setCostoProduccion(double costoProduccion) {
    	this.costoProduccion = costoProduccion;
    }

    public int getStockActual() {
    	return stockActual;
    }
    public void setStockActual(int stockActual) { 
    	this.stockActual = stockActual;
    }

    public int getStockMinimo() { 
    	return stockMinimo; 
    }
    public void setStockMinimo(int stockMinimo) { 
    	this.stockMinimo = stockMinimo;
    }

    public boolean isEsTemporada() { 
    	return esTemporada; 
    }
    public void setEsTemporada(boolean esTemporada) { 
    	this.esTemporada = esTemporada; 
    }

    public String getRutaImagen() { 
    	return rutaImagen;
    }
    public void setRutaImagen(String rutaImagen) { this.rutaImagen = rutaImagen; }
}