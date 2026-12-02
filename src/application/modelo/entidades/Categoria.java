package application.modelo.entidades;

public class Categoria extends EntidadBase {
    private String nombre;
    private String descripcion;

    public Categoria() { 
    	super(); 
    }

    public Categoria(int id, String nombre, String descripcion, boolean activo) {
        super(id, activo);
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    @Override
    public String obtenerResumen() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre; 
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
}