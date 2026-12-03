package org.gastos.appgastos.entity;

import java.time.LocalDate;

public class Movimiento {
    private int idMovimiento;
    private String concepto;
    private double cantidad;
    private LocalDate fecha;
    private boolean esFijo;
    private String metodoPago;
    private int idCuenta;
    private int idCategoria;
    private String nombreCategoria;

    public Movimiento() {}

    public Movimiento(int idMovimiento, String concepto, double cantidad, LocalDate fecha,
                      boolean esFijo, String metodoPago,  int idCuenta, int idCategoria) {
        this.idMovimiento = idMovimiento;
        this.concepto = concepto;
        this.cantidad = cantidad;
        this.fecha = fecha;
        this.esFijo = esFijo;
        this.metodoPago = metodoPago;
        this.idCuenta = idCuenta;
        this.idCategoria = idCategoria;
    }

    public Movimiento(String concepto, double cantidad, LocalDate fecha,
                      boolean esFijo, String metodoPago,  int idCuenta, int idCategoria) {
        this.concepto = concepto;
        this.cantidad = cantidad;
        this.fecha = fecha;
        this.esFijo = esFijo;
        this.metodoPago = metodoPago;
        this.idCuenta = idCuenta;
        this.idCategoria = idCategoria;
    }

    public int getIdMovimiento() {
        return this.idMovimiento;
    }

    public void setIdMovimiento(int idMovimiento) {
        this.idMovimiento = idMovimiento;
    }

    public String getConcepto() {
        return this.concepto;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    public double getCantidad() {
        return this.cantidad;
    }

    public void setCantidad(double cantidad) {
        this.cantidad = cantidad;
    }

    public LocalDate getFecha() {
        return this.fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public boolean isEsFijo() {
        return this.esFijo;
    }

    public void setEsFijo(boolean esFijo) {
        this.esFijo = esFijo;
    }

    public String getMetodoPago() {
        return this.metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public int getIdCuenta() {
        return this.idCuenta;
    }

    public void setIdCuenta(int idCuenta) {
        this.idCuenta = idCuenta;
    }

    public int getIdCategoria() {
        return this.idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getNombreCategoria() { return this.nombreCategoria; }

    public void setNombreCategoria(String nombreCategoria) { this.nombreCategoria = nombreCategoria; }

    @Override
    public String toString() {
        return "Movimiento{" +
                "idMovimiento=" + this.idMovimiento +
                ", concepto='" + this.concepto + '\'' +
                ", cantidad=" + this.cantidad +
                ", fecha=" + this.fecha +
                ", esFijo=" + this.esFijo +
                ", metodoPago='" + this.metodoPago + '\'' +
                ", idCuenta=" + this.idCuenta +
                ", idCategoria=" + this.idCategoria +
                '}';
    }
}