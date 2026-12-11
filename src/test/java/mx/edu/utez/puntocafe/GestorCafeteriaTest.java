package mx.edu.utez.puntocafe;

import mx.edu.utez.puntocafe.model.ItemMenu;
import mx.edu.utez.puntocafe.model.Pedido;
import mx.edu.utez.puntocafe.model.Usuario;
import mx.edu.utez.puntocafe.service.GestorCafeteria;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GestorCafeteriaTest {

    private int stockDe(GestorCafeteria gestor, String nombre) {
        for (int i = 0; i < gestor.getItemsMenu().size(); i++) {
            ItemMenu item = gestor.getItemsMenu().get(i);
            if (item.getNombre().equalsIgnoreCase(nombre)) {
                return item.getStockActual();
            }
        }
        return -1;
    }

    @Test
    void verificarTodasLasEstructurasYStockSincronizado() {
        GestorCafeteria gestor = new GestorCafeteria();
        Usuario david = new Usuario(1, "David Alegría Rojas", "20243tn045@utez.edu.mx",
                "20243tn045", "123456", "777 234 8910", "4° A", "Estudiante");

        int stockTacosAntes = stockDe(gestor, "Tacos Dorados");
        int stockCocaAntes = stockDe(gestor, "Coca");

        String msg = gestor.registrarPedidoMultiple(
                david,
                david.getNombreCompleto(),
                new String[]{"Tacos Dorados", "Coca"},
                new String[]{"2", "1"}
        );
        assertFalse(msg.startsWith("ERROR"), msg);
        assertEquals(stockTacosAntes - 2, stockDe(gestor, "Tacos Dorados"));
        assertEquals(stockCocaAntes - 1, stockDe(gestor, "Coca"));

        gestor.ordenarPedidosAlfabeticamente();
        List<Pedido> ordenados = gestor.getListaPedidos();
        assertEquals("David Alegría Rojas", ordenados.get(0).getNombreCliente());
        assertEquals("Jimena Bautista", ordenados.get(1).getNombreCliente());
        assertEquals("Joselyn Bustos", ordenados.get(2).getNombreCliente());

        assertEquals("Joselyn Bustos", gestor.getSiguienteEnFila().getNombreCliente());
        gestor.atenderSiguiente();
        assertEquals(50.0, gestor.getTotalVendidoDia(), 0.01);

        gestor.deshacerUltimoPedidoPorCliente(david);
        assertEquals(stockTacosAntes, stockDe(gestor, "Tacos Dorados"));
        assertEquals(stockCocaAntes, stockDe(gestor, "Coca"));

        gestor.agregarProducto("Chilaquiles", "Comida", 60.0, 15);
        assertEquals(15, stockDe(gestor, "Chilaquiles"));

        List<ItemMenu> porPrecio = gestor.getItemsMenuOrdenadosPorPrecio();
        assertEquals("Dulce", porPrecio.get(0).getNombre());
        assertEquals("Chilaquiles", porPrecio.get(porPrecio.size() - 1).getNombre());

        Pedido encontradoBinaria = gestor.buscarPorId(2);
        assertNotNull(encontradoBinaria);
        assertEquals("Jimena Bautista", encontradoBinaria.getNombreCliente());
        assertNull(gestor.buscarPorId(999));

        List<Pedido> busqPorIdTexto = gestor.buscarPorNombre("#2");
        assertEquals(1, busqPorIdTexto.size());
        assertEquals(2, busqPorIdTexto.get(0).getId());
    }
}
