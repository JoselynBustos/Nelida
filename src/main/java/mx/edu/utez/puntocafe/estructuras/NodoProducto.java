package mx.edu.utez.puntocafe.estructuras;

import mx.edu.utez.puntocafe.model.ItemMenu;

public class NodoProducto {
    public ItemMenu dato;
    public NodoProducto anterior;
    public NodoProducto siguiente;

    public NodoProducto(ItemMenu dato) {
        this.dato = dato;
        this.anterior = null;
        this.siguiente = null;
    }
}
