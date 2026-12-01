package application.modelo.entidades;

import java.time.LocalDateTime;

public abstract class EntidadBase {
    protected int id;
    protected boolean activo;
    protected LocalDateTime fechaRegistro;

    public EntidadBase() {
        this.activo = true;
        this.fechaRegistro = LocalDateTime.now();
    }

    public EntidadBase(int id, boolean activo) {
        this.id = id;
        this.activo = activo;
    }

    // Método abstracto que obliga a cada entidad hija a devolver su descripción resumida
    public abstract String obtenerResumen();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}