package mx.edu.utez.puntocafe.service;

import mx.edu.utez.puntocafe.algoritmos.AlgoritmosCafeteria;
import mx.edu.utez.puntocafe.bd.ConexionBD;
import mx.edu.utez.puntocafe.estructuras.ArbolPedidos;
import mx.edu.utez.puntocafe.estructuras.ColaPedidos;
import mx.edu.utez.puntocafe.estructuras.ListaDobleProductos;
import mx.edu.utez.puntocafe.estructuras.ListaPedidos;
import mx.edu.utez.puntocafe.estructuras.PilaPedidos;
import mx.edu.utez.puntocafe.model.DetallePedido;
import mx.edu.utez.puntocafe.model.ItemMenu;
import mx.edu.utez.puntocafe.model.Pedido;
import mx.edu.utez.puntocafe.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GestorCafeteria {

    public static int totalPedidos = 0;
    public static final double precioProducto = 32.50;

    private final String[] menu = {
        "Café", "Coca", "Torta", "Dulce", "Enchiladas", "Tacos Dorados", "Acorazado"
    };
    private final String[] categoriasMenu = {
        "Bebidas", "Bebidas", "Comida", "Postres", "Comida", "Comida", "Comida"
    };
    private final double[] preciosMenu = {
        32.50, 22.00, 45.00, 15.00, 55.00, 50.00, 48.00
    };
    private final int[] stock = {
        20, 25, 15, 30, 11, 12, 10
    };

    private final ListaDobleProductos catalogoProductos = new ListaDobleProductos();

    private final ListaPedidos listaPedidos = new ListaPedidos();

    private final ColaPedidos filaAtencion = new ColaPedidos();

    private final PilaPedidos historial = new PilaPedidos();

    private final ArbolPedidos arbolPedidos = new ArbolPedidos();

    private int secuenciaId = 1;
    private int secuenciaProductoId = 0;
    private double totalVendidoDia = 0.0;
    private int pedidosAtendidosDia = 0;

    public GestorCafeteria() {
        for (int i = 0; i < menu.length; i++) {
            catalogoProductos.insertarAlFinal(new ItemMenu(
                    secuenciaProductoId++,
                    menu[i],
                    categoriasMenu[i],
                    preciosMenu[i],
                    stock[i]
            ));
        }
        cargarDatosIniciales();
    }

    private void cargarDatosIniciales() {
        registrarPedidoInicial(2, "20253ds021@utez.edu.mx", "Joselyn Bustos", "Tacos Dorados", "09:15 am");
        registrarPedidoInicial(3, "jimena@utez.edu.mx", "Jimena Bautista", "Acorazado", "09:17 am");
    }

    private void registrarPedidoInicial(int idUsuario, String correo, String nombreCliente, String producto, String hora) {
        ItemMenu item = catalogoProductos.buscarPorNombre(producto);
        if (item == null || item.getStockActual() <= 0) {
            return;
        }
        cambiarStockProducto(item, item.getStockActual() - 1);
        Pedido nuevo = new Pedido(
                secuenciaId++,
                idUsuario,
                correo,
                nombreCliente,
                item.getNombre(),
                item.getCategoria(),
                item.getPrecio(),
                "Esperando",
                hora
        );
        listaPedidos.insertar(nuevo);
        filaAtencion.encolar(nuevo);
        historial.push(nuevo);
        arbolPedidos.insertar(nuevo);
        totalPedidos++;
    }

    public String registrarPedidoMultiple(Usuario propietario, String nombreCliente,
                                          String[] productos, String[] cantidades) {
        String nombreFinal;
        if (nombreCliente != null && !nombreCliente.trim().isEmpty()) {
            nombreFinal = nombreCliente.trim();
        } else if (propietario != null) {
            nombreFinal = propietario.getNombreCompleto();
        } else {
            nombreFinal = "";
        }

        if (nombreFinal.isEmpty()) {
            return "ERROR: El nombre del cliente es obligatorio.";
        }
        if (productos == null || productos.length == 0) {
            return "ERROR: Debes seleccionar al menos un producto.";
        }

        ArrayList<String> nombresAgrupados = new ArrayList<>();
        ArrayList<Integer> cantidadesAgrupadas = new ArrayList<>();
        agruparProductos(productos, cantidades, nombresAgrupados, cantidadesAgrupadas);

        if (nombresAgrupados.isEmpty()) {
            return "ERROR: Debes seleccionar al menos un producto válido.";
        }

        for (int i = 0; i < nombresAgrupados.size(); i++) {
            String nombreProd = nombresAgrupados.get(i);
            int cantSolicitada = cantidadesAgrupadas.get(i);
            ItemMenu item = catalogoProductos.buscarPorNombre(nombreProd);

            if (item == null) {
                return "ERROR: El producto '" + nombreProd + "' no existe en el menú.";
            }
            if (item.getStockActual() < cantSolicitada) {
                return "ERROR: Stock insuficiente para " + item.getNombre()
                        + " (solicitado: " + cantSolicitada + ", disponible: " + item.getStockActual() + ").";
            }
        }

        ArrayList<DetallePedido> detalles = new ArrayList<>();
        for (int i = 0; i < nombresAgrupados.size(); i++) {
            ItemMenu item = catalogoProductos.buscarPorNombre(nombresAgrupados.get(i));
            int cant = cantidadesAgrupadas.get(i);
            cambiarStockProducto(item, item.getStockActual() - cant);
            detalles.add(new DetallePedido(item.getNombre(), item.getCategoria(), cant, item.getPrecio()));
        }

        String horaActual = LocalTime.now()
                .format(DateTimeFormatter.ofPattern("hh:mm a", Locale.US))
                .toLowerCase();

        int idUsr = propietario != null ? propietario.getId() : 0;
        String correoUsr = propietario != null ? propietario.getCorreo() : "";

        Pedido nuevo = new Pedido(
                secuenciaId++,
                idUsr,
                correoUsr,
                nombreFinal,
                "",
                "",
                0.0,
                "Esperando",
                horaActual
        );
        nuevo.setDetalles(detalles);

        listaPedidos.insertar(nuevo);
        filaAtencion.encolar(nuevo);
        historial.push(nuevo);
        arbolPedidos.insertar(nuevo);
        totalPedidos++;
        insertarPedidoEnBD(nuevo);

        return "Turno #" + nuevo.getId() + " registrado: " + nuevo.getProducto()
                + " (Total: $" + String.format("%.2f", nuevo.getPrecio()) + ").";
    }

    public String modificarPedidoMultiple(int id, Usuario solicitante, boolean validarPropietario,
                                          String nuevoNombre, String[] productos, String[] cantidades) {
        Pedido pedido = buscarPorId(id);
        if (pedido == null) {
            return "ERROR: No se encontró el turno #" + id + ".";
        }
        if (validarPropietario && !pedido.perteneceAUsuario(solicitante)) {
            return "ERROR: No puedes modificar la orden de otro estudiante.";
        }
        if (productos == null || productos.length == 0) {
            return "ERROR: La orden debe tener al menos un producto.";
        }

        ArrayList<String> nombresNuevos = new ArrayList<>();
        ArrayList<Integer> cantidadesNuevas = new ArrayList<>();
        agruparProductos(productos, cantidades, nombresNuevos, cantidadesNuevas);

        if (nombresNuevos.isEmpty()) {
            return "ERROR: Selecciona al menos un producto válido.";
        }

        ArrayList<DetallePedido> detallesAnteriores = new ArrayList<>(pedido.getDetalles());
        for (int i = 0; i < detallesAnteriores.size(); i++) {
            DetallePedido detAnt = detallesAnteriores.get(i);
            ItemMenu itemAnt = catalogoProductos.buscarPorNombre(detAnt.getProducto());
            if (itemAnt != null) {
                cambiarStockProducto(itemAnt, itemAnt.getStockActual() + detAnt.getCantidad());
            }
        }

        for (int i = 0; i < nombresNuevos.size(); i++) {
            ItemMenu item = catalogoProductos.buscarPorNombre(nombresNuevos.get(i));
            int cant = cantidadesNuevas.get(i);
            if (item == null || item.getStockActual() < cant) {

                for (int j = 0; j < detallesAnteriores.size(); j++) {
                    DetallePedido detAnt = detallesAnteriores.get(j);
                    ItemMenu itemAnt = catalogoProductos.buscarPorNombre(detAnt.getProducto());
                    if (itemAnt != null) {
                        cambiarStockProducto(itemAnt, itemAnt.getStockActual() - detAnt.getCantidad());
                    }
                }
                int disp = (item != null) ? item.getStockActual() : 0;
                return "ERROR: No hay stock suficiente de " + nombresNuevos.get(i) + " (disponible: " + disp + ").";
            }
        }

        ArrayList<DetallePedido> nuevosDetalles = new ArrayList<>();
        for (int i = 0; i < nombresNuevos.size(); i++) {
            ItemMenu item = catalogoProductos.buscarPorNombre(nombresNuevos.get(i));
            int cant = cantidadesNuevas.get(i);
            cambiarStockProducto(item, item.getStockActual() - cant);
            nuevosDetalles.add(new DetallePedido(item.getNombre(), item.getCategoria(), cant, item.getPrecio()));
        }

        double precioAnterior = pedido.getPrecio();
        if (nuevoNombre != null && !nuevoNombre.trim().isEmpty()) {
            pedido.setNombreCliente(nuevoNombre.trim());
        }
        pedido.setDetalles(nuevosDetalles);

        if ("Atendido".equalsIgnoreCase(pedido.getEstado())) {
            totalVendidoDia = totalVendidoDia - precioAnterior + pedido.getPrecio();
        }

        reconstruirArbol();
        actualizarPedidoEnBD(pedido);

        return "Turno #" + id + " actualizado: " + pedido.getProducto()
                + " (Total: $" + String.format("%.2f", pedido.getPrecio()) + ").";
    }

    public String eliminarPedidoPorCliente(int id, Usuario solicitante) {
        Pedido encontrado = buscarPorId(id);
        if (encontrado == null) {
            return "ERROR: No existe el turno #" + id + ".";
        }
        if (!encontrado.perteneceAUsuario(solicitante)) {
            return "ERROR: No puedes cancelar ni eliminar la orden de otro estudiante.";
        }
        return eliminarPedido(id);
    }

    public String eliminarPedido(int id) {
        Pedido encontrado = buscarPorId(id);
        if (encontrado == null) {
            return "ERROR: No existe el pedido #" + id + ".";
        }

        if ("Esperando".equalsIgnoreCase(encontrado.getEstado())) {
            List<DetallePedido> dets = encontrado.getDetalles();
            for (int i = 0; i < dets.size(); i++) {
                DetallePedido d = dets.get(i);
                ItemMenu item = catalogoProductos.buscarPorNombre(d.getProducto());
                if (item != null) {
                    cambiarStockProducto(item, item.getStockActual() + d.getCantidad());
                }
            }
        } else {
            totalVendidoDia = Math.max(0, totalVendidoDia - encontrado.getPrecio());
            pedidosAtendidosDia = Math.max(0, pedidosAtendidosDia - 1);
        }

        listaPedidos.eliminarPorId(id);
        filaAtencion.eliminarPorId(id);
        historial.eliminarPorId(id);
        reconstruirArbol();
        totalPedidos = Math.max(0, totalPedidos - 1);
        eliminarPedidoEnBD(id);

        return "Turno #" + id + " (" + encontrado.getProducto() + ") cancelado y eliminado.";
    }

    public String deshacerUltimoPedidoPorCliente(Usuario solicitante) {
        if (historial.estaVacia()) {
            return "ERROR: No hay pedidos recientes para deshacer.";
        }
        Pedido ultimoPropio = historial.buscarUltimoDeUsuario(solicitante);
        if (ultimoPropio == null) {
            return "ERROR: No tienes pedidos propios recientes para deshacer.";
        }
        return eliminarPedido(ultimoPropio.getId());
    }

    public String deshacerUltimoPedido() {
        if (historial.estaVacia()) {
            return "ERROR: No hay pedidos recientes en la pila para deshacer.";
        }
        Pedido ultimo = historial.peek();
        return eliminarPedido(ultimo.getId());
    }

    public String atenderSiguiente() {
        if (filaAtencion.estaVacia()) {
            return "ERROR: No hay clientes esperando en la fila de atención.";
        }
        Pedido atendido = filaAtencion.desencolar();
        atendido.setEstado("Atendido");
        totalVendidoDia += atendido.getPrecio();
        pedidosAtendidosDia++;
        actualizarPedidoEnBD(atendido);

        return "Se atendió y cobró el turno #" + atendido.getId() + " de " + atendido.getNombreCliente()
                + " — " + atendido.getProducto()
                + " ($" + String.format("%.2f", atendido.getPrecio()) + ").";
    }

    public String cobrarPedidoPorId(int id) {
        Pedido pedido = buscarPorId(id);
        if (pedido == null) {
            return "ERROR: No se encontró el turno #" + id + ".";
        }
        if ("Atendido".equalsIgnoreCase(pedido.getEstado())) {
            return "ERROR: El turno #" + id + " ya fue cobrado y atendido.";
        }
        filaAtencion.eliminarPorId(id);
        pedido.setEstado("Atendido");
        totalVendidoDia += pedido.getPrecio();
        pedidosAtendidosDia++;
        actualizarPedidoEnBD(pedido);

        return "Se cobró y entregó el turno #" + pedido.getId() + " de " + pedido.getNombreCliente()
                + " ($" + String.format("%.2f", pedido.getPrecio()) + ").";
    }

    public String ordenarPedidosAlfabeticamente() {
        if (listaPedidos.estaVacia()) {
            return "ERROR: No hay pedidos registrados para ordenar.";
        }
        List<Pedido> todos = listaPedidos.obtenerTodos();
        Pedido[] arreglo = new Pedido[todos.size()];
        for (int i = 0; i < todos.size(); i++) {
            arreglo[i] = todos.get(i);
        }

        AlgoritmosCafeteria.ordenarBurbujaPorNombre(arreglo);

        List<Pedido> ordenados = new ArrayList<>();
        for (int i = 0; i < arreglo.length; i++) {
            ordenados.add(arreglo[i]);
        }
        listaPedidos.reemplazarTodos(ordenados);
        return "Pedidos organizados alfabéticamente (A-Z) con Ordenamiento Burbuja.";
    }

    public List<ItemMenu> getItemsMenuOrdenadosPorPrecio() {
        List<ItemMenu> todos = catalogoProductos.obtenerTodos();
        ItemMenu[] arreglo = new ItemMenu[todos.size()];
        for (int i = 0; i < todos.size(); i++) {
            arreglo[i] = todos.get(i);
        }

        AlgoritmosCafeteria.ordenarBurbujaPorPrecio(arreglo);

        List<ItemMenu> ordenados = new ArrayList<>();
        for (int i = 0; i < arreglo.length; i++) {
            ordenados.add(arreglo[i]);
        }
        return ordenados;
    }

    private void reconstruirArbol() {
        arbolPedidos.limpiar();
        List<Pedido> todos = listaPedidos.obtenerTodos();
        for (int i = 0; i < todos.size(); i++) {
            arbolPedidos.insertar(todos.get(i));
        }
    }

    public List<Pedido> buscarPorNombre(String termino) {
        if (termino == null || termino.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String limpio = termino.trim();
        if (limpio.startsWith("#")) {
            limpio = limpio.substring(1).trim();
        }

        try {
            int idBuscado = Integer.parseInt(limpio);
            Pedido encontrado = buscarPorId(idBuscado);
            List<Pedido> resultado = new ArrayList<>();
            if (encontrado != null) {
                resultado.add(encontrado);
            }
            return resultado;
        } catch (NumberFormatException ignored) {
            return listaPedidos.buscarPorNombre(termino);
        }
    }

    public Pedido buscarPorId(int id) {
        List<Pedido> todos = listaPedidos.obtenerTodos();
        if (todos.isEmpty()) {
            return null;
        }
        Pedido[] arreglo = new Pedido[todos.size()];
        for (int i = 0; i < todos.size(); i++) {
            arreglo[i] = todos.get(i);
        }

        AlgoritmosCafeteria.ordenarBurbujaPorId(arreglo);
        return AlgoritmosCafeteria.busquedaBinariaPorId(arreglo, id);
    }

    public String agregarProducto(String nombre, String categoria, double precio, int stockInicial) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return "ERROR: El nombre del producto es obligatorio.";
        }
        if (catalogoProductos.buscarPorNombre(nombre) != null) {
            return "ERROR: Ya existe un producto con el nombre " + nombre.trim() + ".";
        }
        String cat = (categoria == null || categoria.trim().isEmpty()) ? "Comida" : categoria.trim();
        ItemMenu nuevo = new ItemMenu(
                secuenciaProductoId++,
                nombre.trim(),
                cat,
                Math.max(0, precio),
                Math.max(0, stockInicial)
        );
        catalogoProductos.insertarAlFinal(nuevo);
        return "Producto '" + nuevo.getNombre() + "' agregado al catálogo con éxito.";
    }

    public String modificarProducto(int indice, String nombre, String categoria, double precio, int nuevoStock) {
        ItemMenu item = catalogoProductos.buscarPorIndice(indice);
        if (item == null) {
            return "ERROR: No se encontró el producto a modificar.";
        }
        if (nombre != null && !nombre.trim().isEmpty()) {
            item.setNombre(nombre.trim());
        }
        if (categoria != null && !categoria.trim().isEmpty()) {
            item.setCategoria(categoria.trim());
        }
        item.setPrecio(Math.max(0, precio));
        cambiarStockProducto(item, Math.max(0, nuevoStock));
        return "Producto '" + item.getNombre() + "' actualizado correctamente.";
    }

    public String eliminarProducto(int indice) {
        ItemMenu item = catalogoProductos.buscarPorIndice(indice);
        if (item == null) {
            return "ERROR: No se encontró el producto a eliminar.";
        }
        catalogoProductos.eliminarPorIndice(indice);
        return "Producto '" + item.getNombre() + "' eliminado del menú.";
    }

    public String actualizarStock(int indiceProducto, int nuevoStock) {
        ItemMenu item = catalogoProductos.buscarPorIndice(indiceProducto);
        if (item == null) {
            return "ERROR: Producto no encontrado.";
        }
        if (nuevoStock < 0) {
            return "ERROR: El stock no puede ser negativo.";
        }
        cambiarStockProducto(item, nuevoStock);
        return "Stock de " + item.getNombre() + " actualizado a " + nuevoStock + " unidades.";
    }

    public ItemMenu buscarProductoPorIndice(int indice) {
        return catalogoProductos.buscarPorIndice(indice);
    }

    private void cambiarStockProducto(ItemMenu item, int nuevoValor) {
        item.setStockActual(nuevoValor);
        if (item.getIndice() >= 0 && item.getIndice() < stock.length) {
            stock[item.getIndice()] = nuevoValor;
        }
    }

    private void agruparProductos(String[] productos, String[] cantidades,
                                  ArrayList<String> nombresSalida, ArrayList<Integer> cantidadesSalida) {
        for (int i = 0; i < productos.length; i++) {
            String prod = productos[i];
            if (prod == null || prod.trim().isEmpty()) {
                continue;
            }
            int cant = 1;
            if (cantidades != null && i < cantidades.length && cantidades[i] != null) {
                try {
                    cant = Math.max(1, Integer.parseInt(cantidades[i].trim()));
                } catch (NumberFormatException e) {
                    cant = 1;
                }
            }

            String nombreLimpio = prod.trim();
            int posicionExistente = -1;
            for (int j = 0; j < nombresSalida.size(); j++) {
                if (nombresSalida.get(j).equalsIgnoreCase(nombreLimpio)) {
                    posicionExistente = j;
                    break;
                }
            }

            if (posicionExistente != -1) {
                cantidadesSalida.set(posicionExistente, cantidadesSalida.get(posicionExistente) + cant);
            } else {
                nombresSalida.add(nombreLimpio);
                cantidadesSalida.add(cant);
            }
        }
    }

    private void insertarPedidoEnBD(Pedido p) {
        if (!ConexionBD.estaHabilitada()) {
            return;
        }
        String sql = "INSERT INTO PEDIDOS_CAFE (NOMBRE_CLIENTE, PRODUCTO, CATEGORIA, PRECIO, ESTADO, HORA) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombreCliente());
            ps.setString(2, p.getProducto());
            ps.setString(3, p.getCategoria());
            ps.setDouble(4, p.getPrecio());
            ps.setString(5, p.getEstado());
            ps.setString(6, p.getHora());
            ps.executeUpdate();
        } catch (Exception ignored) {
        }
    }

    private void actualizarPedidoEnBD(Pedido p) {
        if (!ConexionBD.estaHabilitada()) {
            return;
        }
        String sql = "UPDATE PEDIDOS_CAFE SET NOMBRE_CLIENTE = ?, PRODUCTO = ?, CATEGORIA = ?, PRECIO = ?, ESTADO = ? WHERE ID_PEDIDO = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombreCliente());
            ps.setString(2, p.getProducto());
            ps.setString(3, p.getCategoria());
            ps.setDouble(4, p.getPrecio());
            ps.setString(5, p.getEstado());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        } catch (Exception ignored) {
        }
    }

    private void eliminarPedidoEnBD(int id) {
        if (!ConexionBD.estaHabilitada()) {
            return;
        }
        String sql = "DELETE FROM PEDIDOS_CAFE WHERE ID_PEDIDO = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception ignored) {
        }
    }

    public String[] getMenu() {
        return menu;
    }

    public List<ItemMenu> getItemsMenu() {
        return catalogoProductos.obtenerTodos();
    }

    public List<Pedido> getListaPedidos() {
        return listaPedidos.obtenerTodos();
    }

    public List<Pedido> getFilaAtencion() {
        return filaAtencion.obtenerTodos();
    }

    public List<Pedido> getHistorialPila() {
        return historial.obtenerTodos();
    }

    public List<Pedido> getPedidosOrdenadosArbol() {
        return arbolPedidos.obtenerEnOrdenAlfabetico();
    }

    public Pedido getUltimoEnPila() {
        return historial.peek();
    }

    public Pedido getUltimoPropioEnPila(Usuario u) {
        return historial.buscarUltimoDeUsuario(u);
    }

    public Pedido getSiguienteEnFila() {
        return filaAtencion.verFrente();
    }

    public int getTotalPedidos() {
        return totalPedidos;
    }

    public double getTotalVendidoDia() {
        return totalVendidoDia;
    }

    public int getPedidosAtendidosDia() {
        return pedidosAtendidosDia;
    }

    public int getClientesEsperando() {
        return filaAtencion.tamano();
    }
}
