package mx.edu.utez.puntocafe.estructuras;

import mx.edu.utez.puntocafe.model.Pedido;
import mx.edu.utez.puntocafe.model.Usuario;
import java.util.ArrayList;
import java.util.List;

public class PilaPedidos {
    private NodoPedido cima;

    public PilaPedidos() {
        this.cima = null;
    }

    public boolean estaVacia() {
        return cima == null;
    }

    public void push(Pedido pedido) {
        NodoPedido nuevo = new NodoPedido(pedido);
        nuevo.siguiente = cima;
        cima = nuevo;
    }

    public Pedido pop() {
        if (estaVacia()) {
            return null;
        }
        Pedido retirado = cima.dato;
        cima = cima.siguiente;
        return retirado;
    }

    public Pedido peek() {
        if (estaVacia()) {
            return null;
        }
        return cima.dato;
    }

    public Pedido buscarUltimoDeUsuario(Usuario u) {
        if (u == null) {
            return null;
        }
        NodoPedido actual = cima;
        while (actual != null) {
            if (actual.dato.perteneceAUsuario(u)) {
                return actual.dato;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    public boolean eliminarPorId(int id) {
        if (estaVacia()) {
            return false;
        }
        if (cima.dato.getId() == id) {
            cima = cima.siguiente;
            return true;
        }
        NodoPedido actual = cima;
        while (actual.siguiente != null) {
            if (actual.siguiente.dato.getId() == id) {
                actual.siguiente = actual.siguiente.siguiente;
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    public List<Pedido> obtenerTodos() {
        List<Pedido> resultado = new ArrayList<>();
        NodoPedido actual = cima;
        while (actual != null) {
            resultado.add(actual.dato);
            actual = actual.siguiente;
        }
        return resultado;
    }
}
