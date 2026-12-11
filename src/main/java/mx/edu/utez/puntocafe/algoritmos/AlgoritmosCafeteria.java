package mx.edu.utez.puntocafe.algoritmos;

import mx.edu.utez.puntocafe.model.ItemMenu;
import mx.edu.utez.puntocafe.model.Pedido;

public class AlgoritmosCafeteria {

    public static void ordenarBurbujaPorId(Pedido[] arreglo) {
        int n = arreglo.length;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                if (arreglo[j].getId() > arreglo[j + 1].getId()) {
                    Pedido aux = arreglo[j];
                    arreglo[j] = arreglo[j + 1];
                    arreglo[j + 1] = aux;
                }
            }
        }
    }

    public static void ordenarBurbujaPorNombre(Pedido[] arreglo) {
        int n = arreglo.length;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                String nombre1 = arreglo[j].getNombreCliente();
                String nombre2 = arreglo[j + 1].getNombreCliente();
                if (nombre1.compareToIgnoreCase(nombre2) > 0) {
                    Pedido aux = arreglo[j];
                    arreglo[j] = arreglo[j + 1];
                    arreglo[j + 1] = aux;
                }
            }
        }
    }

    public static void ordenarBurbujaPorPrecio(ItemMenu[] arreglo) {
        int n = arreglo.length;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                if (arreglo[j].getPrecio() > arreglo[j + 1].getPrecio()) {
                    ItemMenu aux = arreglo[j];
                    arreglo[j] = arreglo[j + 1];
                    arreglo[j + 1] = aux;
                }
            }
        }
    }

    public static Pedido busquedaBinariaPorId(Pedido[] arregloOrdenado, int idBuscado) {
        int inicio = 0;
        int fin = arregloOrdenado.length - 1;

        while (inicio <= fin) {
            int medio = (inicio + fin) / 2;
            int idMedio = arregloOrdenado[medio].getId();

            if (idMedio == idBuscado) {
                return arregloOrdenado[medio];
            } else if (idMedio < idBuscado) {
                inicio = medio + 1;
            } else {
                fin = medio - 1;
            }
        }
        return null;
    }
}
