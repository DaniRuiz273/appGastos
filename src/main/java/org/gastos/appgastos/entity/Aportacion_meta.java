package org.gastos.appgastos.entity;

import java.time.LocalDate;

public class Aportacion_meta {
    private int idMovimiento;
    private int idMeta;
    private double cantidadAsignada;
    private LocalDate fecha;
    private String concepto;

    public Aportacion_meta() {}

    public Aportacion_meta(int idMovimiento, int idMeta, double cantidadAsignada) {
        this.idMovimiento = idMovimiento;
        this.idMeta = idMeta;
        this.cantidadAsignada = cantidadAsignada;
    }

    public int getIdMovimiento() {
        return this.idMovimiento;
    }

    public void setIdMovimiento(int idMovimiento) {
        this.idMovimiento = idMovimiento;
    }

    public int getIdMeta() {
        return this.idMeta;
    }

    public void setIdMeta(int idMeta) {
        this.idMeta = idMeta;
    }

    public double getCantidadAsignada() {
        return this.cantidadAsignada;
    }

    public void setCantidadAsignada(double cantidadAsignada) {
        this.cantidadAsignada = cantidadAsignada;
    }

    public LocalDate getFecha() {
        return this.fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getConcepto() {
        return this.concepto;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    @Override
    public String toString() {
        return "Aportacion_meta{" +
                "idMovimiento=" + this.idMovimiento +
                ", idMeta=" + this.idMeta +
                ", cantidad_asignada=" + this.cantidadAsignada +
                '}';
    }
}