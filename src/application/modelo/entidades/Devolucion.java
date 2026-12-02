package application.modelo.entidades;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Devolucion extends EntidadBase {
    private int idVenta;
    private String folioVenta;
    private String clienteNombre;
    private int idUsuario;
    private String nombreUsuario;
    private String tipo; // PARCIAL, TOTAL
    private String motivo;
    private double montoDevuelto;
    private double anticipoRetenido;
    private LocalDateTime fechaDevolucion;
    private List<DetalleDevolucion> detalles = new ArrayList<>();

    public Devolucion() { 
    	super(); 
    }

    @Override
    public String obtenerResumen() {
        return "Dev. " + tipo + " - Folio " + folioVenta;
    }

    public String getFechaFormateada() {
        return fechaDevolucion != null ? fechaDevolucion.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "";
    }

    public int getIdVenta() { 
    	return idVenta; 
    }
    public void setIdVenta(int idVenta) { 
    	this.idVenta = idVenta; 
    }

    public String getFolioVenta() { 
    	return folioVenta; 
    }
    public void setFolioVenta(String folioVenta) { 
    	this.folioVenta = folioVenta; 
    }

    public String getClienteNombre() { 
    	return clienteNombre; 
    }
    public void setClienteNombre(String clienteNombre) { 
    	this.clienteNombre = clienteNombre; 
    }

    public int getIdUsuario() { 
    	return idUsuario; 
    }
    public void setIdUsuario(int idUsuario) { 
    	this.idUsuario = idUsuario; 
    }

    public String getNombreUsuario() { 
    	return nombreUsuario; 
    }
    public void setNombreUsuario(String nombreUsuario) { 
    	this.nombreUsuario = nombreUsuario; 
    }

    public String getTipo() { 
    	return tipo; 
    }
    public void setTipo(String tipo) { 
    	this.tipo = tipo; 
    }

    public String getMotivo() { 
    	return motivo; 
    }
    public void setMotivo(String motivo) { 
    	this.motivo = motivo; 
    }

    public double getMontoDevuelto() { 
    	return montoDevuelto; 
    }
    public void setMontoDevuelto(double montoDevuelto) { 
    	this.montoDevuelto = montoDevuelto; 
    }

    public double getAnticipoRetenido() { 
    	return anticipoRetenido; 
    }
    public void setAnticipoRetenido(double anticipoRetenido) { 
    	this.anticipoRetenido = anticipoRetenido; 
    }

    public LocalDateTime getFechaDevolucion() { 
    	return fechaDevolucion; 
    }
    public void setFechaDevolucion(LocalDateTime fechaDevolucion) { 
    	this.fechaDevolucion = fechaDevolucion; 
    }

    public List<DetalleDevolucion> getDetalles() { 
    	return detalles; 
    }
    public void setDetalles(List<DetalleDevolucion> detalles) { 
    	this.detalles = detalles; 
    }
}