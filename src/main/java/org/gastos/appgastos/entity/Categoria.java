package org.gastos.appgastos.entity;
public class Categoria {
    private int idCategoria;
    private String nombre;
    private TipoCategoria tipo;
    private int totalMovimientos;

    public Categoria () {}

    public Categoria (int idCategoria, String nombre, TipoCategoria tipo) {
        this.idCategoria = idCategoria;
        this.nombre = nombre;
        this.tipo = tipo;
    }

    public int getIdCategoria() {
        return this.idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getNombre() {
        return this.nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public TipoCategoria getTipo() {
        return this.tipo;
    }

    public void setTipo(TipoCategoria tipo) {
        this.tipo = tipo;
    }

    public int getTotalMovimientos() {
        return totalMovimientos;
    }

    public void setTotalMovimientos(int totalMovimientos) {
        this.totalMovimientos = totalMovimientos;
    }

    @Override
    public String toString() {
        return this.nombre;
    }
}