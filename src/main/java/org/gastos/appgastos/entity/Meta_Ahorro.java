package org.gastos.appgastos.entity;

import java.time.LocalDate;

public class Meta_Ahorro {
    private int idMeta;
    private String nombre;
    private double cantidadObjetivo;
    private double cantidadActual;
    private LocalDate fechaLimite;
    private int idCuenta;

    public Meta_Ahorro() {}

    public Meta_Ahorro(String nombre, double cantidadObjetivo, double cantidadActual, LocalDate fechaLimite, int idCuenta) {
        this.nombre = nombre;
        this.cantidadObjetivo = cantidadObjetivo;
        this.cantidadActual = cantidadActual;
        this.fechaLimite = fechaLimite;
        this.idCuenta = idCuenta;
    }

    public Meta_Ahorro(int idMeta, String nombre, double cantidadObjetivo, double cantidadActual, LocalDate fechaLimite, int idCuenta) {
        this.idMeta = idMeta;
        this.nombre = nombre;
        this.cantidadObjetivo = cantidadObjetivo;
        this.cantidadActual = cantidadActual;
        this.fechaLimite = fechaLimite;
        this.idCuenta = idCuenta;
    }

    public int getIdMeta() {
        return this.idMeta;
    }

    public void setIdMeta(int idMeta) {
        this.idMeta = idMeta;
    }

    public String getNombre() {
        return this.nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getCantidadObjetivo() {
        return this.cantidadObjetivo;
    }

    public void setCantidadObjetivo(double cantidadObjetivo) {
        this.cantidadObjetivo = cantidadObjetivo;
    }

    public double getCantidadActual() {
        return this.cantidadActual;
    }

    public void setCantidadActual(double cantidadActual) {
        this.cantidadActual = cantidadActual;
    }

    public LocalDate getFechaLimite() {
        return this.fechaLimite;
    }

    public void setFechaLimite(LocalDate fechaLimite) {
        this.fechaLimite = fechaLimite;
    }

    public int getIdCuenta() {
        return this.idCuenta;
    }

    public void setIdCuenta(int idCuenta) {
        this.idCuenta = idCuenta;
    }

    @Override
    public String toString() {
        return "Meta_Ahorro{" +
                "idMeta=" + this.idMeta +
                ", nombre='" + this.nombre + '\'' +
                ", cantidadObjetivo=" + this.cantidadObjetivo +
                ", cantidadActual=" + this.cantidadActual +
                ", fechaLimite=" + this.fechaLimite +
                ", idCuenta=" + this.idCuenta +
                '}';
    }
}