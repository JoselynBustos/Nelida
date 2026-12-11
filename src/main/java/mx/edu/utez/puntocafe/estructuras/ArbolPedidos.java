package mx.edu.utez.puntocafe.estructuras;

import mx.edu.utez.puntocafe.model.Pedido;
import java.util.ArrayList;
import java.util.List;

public class ArbolPedidos {
    private NodoArbol raiz;

    public ArbolPedidos() {

        this.raiz = null;
    }

    public void limpiar() {

        this.raiz = null;
    }

    public void insertar(Pedido pedido) {

        raiz = insertarRecursivo(raiz, pedido);
    }

    private NodoArbol insertarRecursivo(NodoArbol actual, Pedido pedido) {
        if (actual == null) {
            return new NodoArbol(pedido);
        }
        String nombreNuevo = pedido.getNombreCliente();
        String nombreActual = actual.dato.getNombreCliente();

        if (nombreNuevo.compareToIgnoreCase(nombreActual) < 0) {
            actual.izquierdo = insertarRecursivo(actual.izquierdo, pedido);
        } else {
            actual.derecho = insertarRecursivo(actual.derecho, pedido);
        }
        return actual;
    }

    public List<Pedido> obtenerEnOrdenAlfabetico() {
        List<Pedido> ordenados = new ArrayList<>();
        recorridoInOrden(raiz, ordenados);
        return ordenados;
    }

    private void recorridoInOrden(NodoArbol nodo, List<Pedido> lista) {
        if (nodo == null) {
            return;
        }
        recorridoInOrden(nodo.izquierdo, lista);
        lista.add(nodo.dato);
        recorridoInOrden(nodo.derecho, lista);
    }
}
