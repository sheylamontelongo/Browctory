package application.modelo.entidades;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MovimientoInventario extends EntidadBase {
    private int idProducto;
    private int idUsuario;
    private String nombreUsuario;
    private String nombreProducto;
    private String codigoProducto;
    private String tipoMovimiento;
    private int cantidad;
    private int stockAnterior;
    private int stockNuevo;
    private String motivo;
    private LocalDateTime fechaMovimiento;

    public MovimientoInventario() { super(); }

    @Override
    public String obtenerResumen() {
        return tipoMovimiento + " (" + cantidad + ") - " + nombreProducto;
    }

    public String getFechaFormateada() {
        return fechaMovimiento != null
            ? fechaMovimiento.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
            : "";
    }

    public int getIdProducto() { 
    	return idProducto; 
    }
    public void setIdProducto(int idProducto) { 
    	this.idProducto = idProducto; 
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

    public String getNombreProducto() { 
    	return nombreProducto; 
    }
    public void setNombreProducto(String nombreProducto) { 
    	this.nombreProducto = nombreProducto; 
    }

    public String getCodigoProducto() { 
    	return codigoProducto; 
    }
    public void setCodigoProducto(String codigoProducto) { 
    	this.codigoProducto = codigoProducto; 
   }

    public String getTipoMovimiento() { 
    	return tipoMovimiento; 
    }
    public void setTipoMovimiento(String tipoMovimiento) { 
    	this.tipoMovimiento = tipoMovimiento; 
    }

    public int getCantidad() { 
    	return cantidad; 
    }
    public void setCantidad(int cantidad) { 
    	this.cantidad = cantidad; 
    }

    public int getStockAnterior() { 
    	return stockAnterior; 
    }
    public void setStockAnterior(int stockAnterior) { 
    	this.stockAnterior = stockAnterior; 
    }

    public int getStockNuevo() { 
    	return stockNuevo; 
    }
    public void setStockNuevo(int stockNuevo) { 
    	this.stockNuevo = stockNuevo; 
    }

    public String getMotivo() { 
    	return motivo; 
    }
    public void setMotivo(String motivo) { 
    	this.motivo = motivo; 
    }

    public LocalDateTime getFechaMovimiento() { 
    	return fechaMovimiento; 
    }
    public void setFechaMovimiento(LocalDateTime fechaMovimiento) { 
    	this.fechaMovimiento = fechaMovimiento; 
    }
}