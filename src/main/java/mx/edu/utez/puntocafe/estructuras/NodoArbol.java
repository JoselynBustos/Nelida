package mx.edu.utez.puntocafe.estructuras;

import mx.edu.utez.puntocafe.model.Pedido;

public class NodoArbol {
    public Pedido dato;
    public NodoArbol izquierdo;
    public NodoArbol derecho;

    public NodoArbol(Pedido dato) {
        this.dato = dato;
        this.izquierdo = null;
        this.derecho = null;
    }
}
