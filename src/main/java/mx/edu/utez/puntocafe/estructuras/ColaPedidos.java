package mx.edu.utez.puntocafe.estructuras;

import mx.edu.utez.puntocafe.model.Pedido;
import java.util.ArrayList;
import java.util.List;

public class ColaPedidos {
    private NodoPedido frente;
    private NodoPedido fin;
    private int cantidad;

    public ColaPedidos() {
        this.frente = null;
        this.fin = null;
        this.cantidad = 0;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int tamano() {
        return cantidad;
    }

    public void encolar(Pedido pedido) {
        NodoPedido nuevo = new NodoPedido(pedido);
        if (estaVacia()) {
            frente = nuevo;
            fin = nuevo;
        } else {
            fin.siguiente = nuevo;
            fin = nuevo;
        }
        cantidad++;
    }

    public Pedido desencolar() {
        if (estaVacia()) {
            return null;
        }
        Pedido atendido = frente.dato;
        frente = frente.siguiente;
        if (frente == null) {
            fin = null;
        }
        cantidad--;
        return atendido;
    }

    public Pedido verFrente() {
        if (estaVacia()) {
            return null;
        }
        return frente.dato;
    }

    public boolean eliminarPorId(int id) {
        if (estaVacia()) {
            return false;
        }
        if (frente.dato.getId() == id) {
            desencolar();
            return true;
        }
        NodoPedido actual = frente;
        while (actual.siguiente != null) {
            if (actual.siguiente.dato.getId() == id) {
                if (actual.siguiente == fin) {
                    fin = actual;
                }
                actual.siguiente = actual.siguiente.siguiente;
                cantidad--;
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    public List<Pedido> obtenerTodos() {
        List<Pedido> resultado = new ArrayList<>();
        NodoPedido actual = frente;
        while (actual != null) {
            resultado.add(actual.dato);
            actual = actual.siguiente;
        }
        return resultado;
    }
}
