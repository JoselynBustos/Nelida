package mx.edu.utez.puntocafe.model;

import java.io.Serializable;

public class ItemMenu implements Serializable {
    private int indice;
    private String nombre;
    private String categoria;
    private double precio;
    private int stockActual;

    public ItemMenu(int indice, String nombre, String categoria, double precio, int stockActual) {
        this.indice = indice;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.stockActual = stockActual;
    }

    public int getIndice() {
        return indice;
    }

    public void setIndice(int indice) {
        this.indice = indice;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getStockActual() {
        return stockActual;
    }

    public void setStockActual(int stockActual) {
        this.stockActual = stockActual;
    }
}
