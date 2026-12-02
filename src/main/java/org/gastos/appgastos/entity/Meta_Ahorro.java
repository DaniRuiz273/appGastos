package org.gastos.appgastos.entity;

import java.time.LocalDate;

public class Meta_Ahorro {
    private int idMeta;
    private String nombre;
    private double cantidadObjetivo;
    private double cantidadActual;
    private LocalDate fechaLimite;

    public Meta_Ahorro() {}

    public Meta_Ahorro(String nombre, double cantidadObjetivo, double cantidadActual, LocalDate fechaLimite) {
        this.nombre = nombre;
        this.cantidadObjetivo = cantidadObjetivo;
        this.cantidadActual = cantidadActual;
        this.fechaLimite = fechaLimite;
    }

    public Meta_Ahorro(int idMeta, String nombre, double cantidadObjetivo, double cantidadActual, LocalDate fechaLimite) {
        this.idMeta = idMeta;
        this.nombre = nombre;
        this.cantidadObjetivo = cantidadObjetivo;
        this.cantidadActual = cantidadActual;
        this.fechaLimite = fechaLimite;
    }

    public int getIdMeta() {
        return idMeta;
    }

    public void setIdMeta(int idMeta) {
        this.idMeta = idMeta;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getCantidadObjetivo() {
        return cantidadObjetivo;
    }

    public void setCantidadObjetivo(double cantidadObjetivo) {
        this.cantidadObjetivo = cantidadObjetivo;
    }

    public double getCantidadActual() {
        return cantidadActual;
    }

    public void setCantidadActual(double cantidadActual) {
        this.cantidadActual = cantidadActual;
    }

    public LocalDate getFechaLimite() {
        return fechaLimite;
    }

    public void setFechaLimite(LocalDate fechaLimite) {
        this.fechaLimite = fechaLimite;
    }

    @Override
    public String toString() {
        return "Meta_Ahorro{" +
                "idMeta=" + idMeta +
                ", nombre='" + nombre + '\'' +
                ", cantidadObjetivo=" + cantidadObjetivo +
                ", cantidadActual=" + cantidadActual +
                ", fechaLimite=" + fechaLimite +
                '}';
    }
}
