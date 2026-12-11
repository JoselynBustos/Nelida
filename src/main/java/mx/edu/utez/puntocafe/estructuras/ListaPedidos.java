package mx.edu.utez.puntocafe.estructuras;

import mx.edu.utez.puntocafe.model.Pedido;
import java.util.ArrayList;
import java.util.List;

public class ListaPedidos {
    private NodoPedido cabeza;

    public ListaPedidos() {
        this.cabeza = null;
    }

    public boolean estaVacia() {
        return cabeza == null;
    }

    public void insertar(Pedido pedido) {
        NodoPedido nuevo = new NodoPedido(pedido);
        if (cabeza == null) {
            cabeza = nuevo;
            return;
        }
        NodoPedido actual = cabeza;
        while (actual.siguiente != null) {
            actual = actual.siguiente;
        }
        actual.siguiente = nuevo;
    }

    public Pedido buscarPorId(int id) {
        NodoPedido actual = cabeza;
        while (actual != null) {
            if (actual.dato.getId() == id) {
                return actual.dato;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    public List<Pedido> buscarPorNombre(String texto) {
        List<Pedido> encontrados = new ArrayList<>();
        if (texto == null || texto.trim().isEmpty()) {
            return encontrados;
        }
        String criterio = texto.trim().toLowerCase();
        NodoPedido actual = cabeza;
        while (actual != null) {
            String nombre = actual.dato.getNombreCliente().toLowerCase();
            String producto = actual.dato.getProducto().toLowerCase();
            if (nombre.contains(criterio) || producto.contains(criterio)) {
                encontrados.add(actual.dato);
            }
            actual = actual.siguiente;
        }
        return encontrados;
    }

    public boolean eliminarPorId(int id) {
        if (cabeza == null) {
            return false;
        }
        if (cabeza.dato.getId() == id) {
            cabeza = cabeza.siguiente;
            return true;
        }
        NodoPedido actual = cabeza;
        while (actual.siguiente != null) {
            if (actual.siguiente.dato.getId() == id) {
                actual.siguiente = actual.siguiente.siguiente;
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    public void ordenarAlfabeticamente() {
        if (cabeza == null || cabeza.siguiente == null) {
            return;
        }
        boolean huboCambio = true;
        while (huboCambio) {
            huboCambio = false;
            NodoPedido actual = cabeza;
            while (actual.siguiente != null) {
                String nombre1 = actual.dato.getNombreCliente();
                String nombre2 = actual.siguiente.dato.getNombreCliente();
                if (nombre1.compareToIgnoreCase(nombre2) > 0) {
                    Pedido aux = actual.dato;
                    actual.dato = actual.siguiente.dato;
                    actual.siguiente.dato = aux;
                    huboCambio = true;
                }
                actual = actual.siguiente;
            }
        }
    }

    public void reemplazarTodos(List<Pedido> nuevosPedidos) {
        this.cabeza = null;
        for (int i = 0; i < nuevosPedidos.size(); i++) {
            insertar(nuevosPedidos.get(i));
        }
    }

    public List<Pedido> obtenerTodos() {
        List<Pedido> resultado = new ArrayList<>();
        NodoPedido actual = cabeza;
        while (actual != null) {
            resultado.add(actual.dato);
            actual = actual.siguiente;
        }
        return resultado;
    }
}
