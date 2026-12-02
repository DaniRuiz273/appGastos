package org.gastos.appgastos.entity;


public class Cuenta {
    private int idCuenta;
    private double saldoActual;
    private int idUsuario;

    public Cuenta() {}

    public Cuenta( double saldoActual, int idUsuario) {
        this.saldoActual = saldoActual;
        this.idUsuario = idUsuario;
    }

    public Cuenta(int idCuenta, double saldoActual, int idUsuario) {
        this.idCuenta = idCuenta;
        this.saldoActual = saldoActual;
        this.idUsuario = idUsuario;
    }

    public int getIdCuenta() {
        return idCuenta;
    }

    public void setIdCuenta(int idCuenta) {
        this.idCuenta = idCuenta;
    }

    public double getSaldoActual() {
        return saldoActual;
    }

    public void setSaldoActual(double saldoActual) {
        this.saldoActual = saldoActual;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    @Override
    public String toString() {
        return "Cuenta{" +
                "idCuenta=" + idCuenta +
                ", saldoActual=" + saldoActual +
                ", idUsuario=" + idUsuario +
                '}';
    }
}
