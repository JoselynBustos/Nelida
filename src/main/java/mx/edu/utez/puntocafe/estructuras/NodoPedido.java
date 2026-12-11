package mx.edu.utez.puntocafe.estructuras;

import mx.edu.utez.puntocafe.model.Pedido;

public class NodoPedido {
    public Pedido dato;
    public NodoPedido siguiente;

    public NodoPedido(Pedido dato) {
        this.dato = dato;
        this.siguiente = null;
    }
}
