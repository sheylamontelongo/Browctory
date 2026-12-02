package application.modelo.entidades;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Venta extends EntidadBase {
    private String folio;
    private int idUsuario;
    private String nombreUsuario;
    private String clienteNombre;
    private String direccionEntrega;
    private LocalDateTime fechaEntrega;
    private String especificaciones;
    private double subtotal;
    private double impuestos;
    private double descuento;
    private double total;
    private double anticipo;
    private double saldoPendiente;
    private String estado;
    private LocalDateTime fechaVenta;
    private List<DetalleVenta> detalles = new ArrayList<>();

    public Venta() { super(); }

    @Override
    public String obtenerResumen() {
        return folio + " - " + clienteNombre + " ($" + String.format("%.2f", total) + ")";
    }

    public String getFechaVentaFormateada() {
        return fechaVenta != null ? fechaVenta.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "";
    }

    public String getFolio() { 
    	return folio; 
    }
    public void setFolio(String folio) { 
    	this.folio = folio; 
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

    public String getClienteNombre() { 
    	return clienteNombre; 
    }
    public void setClienteNombre(String clienteNombre) { 
    	this.clienteNombre = clienteNombre; 
    }

    public String getDireccionEntrega() { 
    	return direccionEntrega; 
    }
    public void setDireccionEntrega(String direccionEntrega) { 
    	this.direccionEntrega = direccionEntrega; 
    }

    public LocalDateTime getFechaEntrega() { 
    	return fechaEntrega; 
    }
    public void setFechaEntrega(LocalDateTime fechaEntrega) { 
    	this.fechaEntrega = fechaEntrega; 
    }

    public String getEspecificaciones() { 
    	return especificaciones; 
    }
    public void setEspecificaciones(String especificaciones) { 
    	this.especificaciones = especificaciones; 
    }

    public double getSubtotal() { 
    	return subtotal; 
    }
    public void setSubtotal(double subtotal) { 
    	this.subtotal = subtotal; 
    }

    public double getImpuestos() { 
    	return impuestos; 
    }
    public void setImpuestos(double impuestos) { 
    	this.impuestos = impuestos; 
    }

    public double getDescuento() { 
    	return descuento; 
    }
    public void setDescuento(double descuento) { 
    	this.descuento = descuento; 
    }

    public double getTotal() { 
    	return total; 
    }
    public void setTotal(double total) { 
    	this.total = total; 
    }

    public double getAnticipo() { 
    	return anticipo; 
    }
    public void setAnticipo(double anticipo) { 
    	this.anticipo = anticipo; 
    }

    public double getSaldoPendiente() { 
    	return saldoPendiente; 
    }
    public void setSaldoPendiente(double saldoPendiente) { 
    	this.saldoPendiente = saldoPendiente; 
    }

    public String getEstado() { 
    	return estado; 
    }
    public void setEstado(String estado) { 
    	this.estado = estado; 
    }

    public LocalDateTime getFechaVenta() { 
    	return fechaVenta; 
    }
    public void setFechaVenta(LocalDateTime fechaVenta) { 
    	this.fechaVenta = fechaVenta; 
    }

    public List<DetalleVenta> getDetalles() { 
    	return detalles; 
    }
    public void setDetalles(List<DetalleVenta> detalles) { 
    	this.detalles = detalles; 
    }
}