package mx.edu.utez.puntocafe.estructuras;

import mx.edu.utez.puntocafe.model.ItemMenu;
import java.util.ArrayList;
import java.util.List;

public class ListaDobleProductos {
    private NodoProducto cabeza;
    private NodoProducto cola;

    public ListaDobleProductos() {
        this.cabeza = null;
        this.cola = null;
    }

    public boolean estaVacia() {
        return cabeza == null;
    }

    public void insertarAlFinal(ItemMenu producto) {
        NodoProducto nuevo = new NodoProducto(producto);
        if (estaVacia()) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            cola.siguiente = nuevo;
            nuevo.anterior = cola;
            cola = nuevo;
        }
    }

    public ItemMenu buscarPorIndice(int indice) {
        NodoProducto actual = cabeza;
        while (actual != null) {
            if (actual.dato.getIndice() == indice) {
                return actual.dato;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    public ItemMenu buscarPorNombre(String nombre) {
        if (nombre == null) {
            return null;
        }
        String buscado = nombre.trim();
        NodoProducto actual = cabeza;
        while (actual != null) {
            if (actual.dato.getNombre().equalsIgnoreCase(buscado)) {
                return actual.dato;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    public boolean eliminarPorIndice(int indice) {
        NodoProducto actual = cabeza;
        while (actual != null) {
            if (actual.dato.getIndice() == indice) {
                if (actual == cabeza && actual == cola) {
                    cabeza = null;
                    cola = null;
                } else if (actual == cabeza) {
                    cabeza = actual.siguiente;
                    cabeza.anterior = null;
                } else if (actual == cola) {
                    cola = actual.anterior;
                    cola.siguiente = null;
                } else {
                    actual.anterior.siguiente = actual.siguiente;
                    actual.siguiente.anterior = actual.anterior;
                }
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    public List<ItemMenu> obtenerTodos() {
        List<ItemMenu> resultado = new ArrayList<>();
        NodoProducto actual = cabeza;
        while (actual != null) {
            resultado.add(actual.dato);
            actual = actual.siguiente;
        }
        return resultado;
    }
}
