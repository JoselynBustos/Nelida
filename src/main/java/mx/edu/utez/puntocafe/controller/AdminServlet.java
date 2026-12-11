package mx.edu.utez.puntocafe.controller;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.puntocafe.dao.UsuarioDAO;
import mx.edu.utez.puntocafe.model.ItemMenu;
import mx.edu.utez.puntocafe.model.Pedido;
import mx.edu.utez.puntocafe.service.GestorCafeteria;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "AdminServlet", urlPatterns = {"/admin"})
public class AdminServlet extends HttpServlet {

    private static final String ATTR_GESTOR = "GESTOR_PUNTO_CAFE";
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    private GestorCafeteria obtenerGestor(HttpServletRequest req) {
        ServletContext ctx = req.getServletContext();
        synchronized (ctx) {
            GestorCafeteria gestor = (GestorCafeteria) ctx.getAttribute(ATTR_GESTOR);
            if (gestor == null) {
                gestor = new GestorCafeteria();
                ctx.setAttribute(ATTR_GESTOR, gestor);
            }
            return gestor;
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("usuarioActivo") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        GestorCafeteria gestor = obtenerGestor(req);

        String editarProdParam = req.getParameter("editarProd");
        if (editarProdParam != null && !editarProdParam.trim().isEmpty()) {
            try {
                int idx = Integer.parseInt(editarProdParam.trim());
                ItemMenu prodEditar = gestor.buscarProductoPorIndice(idx);
                req.setAttribute("productoEditar", prodEditar);
            } catch (NumberFormatException ignored) {
            }
        }

        String buscar = req.getParameter("buscar");
        if (buscar != null && !buscar.trim().isEmpty()) {
            List<Pedido> resultados = gestor.buscarPorNombre(buscar);
            req.setAttribute("terminoBusqueda", buscar.trim());
            req.setAttribute("listaPedidos", resultados);
        } else {
            req.setAttribute("listaPedidos", gestor.getListaPedidos());
        }

        req.setAttribute("itemsMenu", gestor.getItemsMenu());
        req.setAttribute("filaAtencion", gestor.getFilaAtencion());
        req.setAttribute("historialPila", gestor.getHistorialPila());
        req.setAttribute("totalPedidos", gestor.getTotalPedidos());
        req.setAttribute("totalVendidoDia", gestor.getTotalVendidoDia());
        req.setAttribute("pedidosAtendidosDia", gestor.getPedidosAtendidosDia());
        req.setAttribute("clientesEsperando", gestor.getClientesEsperando());
        req.setAttribute("listaUsuarios", usuarioDAO.listarUsuarios());

        req.getRequestDispatcher("/WEB-INF/views/admin.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("usuarioActivo") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        GestorCafeteria gestor = obtenerGestor(req);
        String accion = req.getParameter("accion");
        String resultado;

        if ("agregarProducto".equals(accion)) {
            try {
                String nombre = req.getParameter("nombre");
                String categoria = req.getParameter("categoria");
                double precio = Double.parseDouble(req.getParameter("precio"));
                int stock = Integer.parseInt(req.getParameter("stock"));
                resultado = gestor.agregarProducto(nombre, categoria, precio, stock);
            } catch (NumberFormatException e) {
                resultado = "ERROR: Precio o stock inválidos.";
            }
        } else if ("modificarProducto".equals(accion)) {
            try {
                int indice = Integer.parseInt(req.getParameter("indice"));
                String nombre = req.getParameter("nombre");
                String categoria = req.getParameter("categoria");
                double precio = Double.parseDouble(req.getParameter("precio"));
                int stock = Integer.parseInt(req.getParameter("stock"));
                resultado = gestor.modificarProducto(indice, nombre, categoria, precio, stock);
            } catch (NumberFormatException e) {
                resultado = "ERROR: Datos de producto inválidos.";
            }
        } else if ("ajustarStock".equals(accion)) {
            try {
                int indice = Integer.parseInt(req.getParameter("indice"));
                int nuevoStock = Integer.parseInt(req.getParameter("nuevoStock"));
                resultado = gestor.actualizarStock(indice, nuevoStock);
            } catch (NumberFormatException e) {
                resultado = "ERROR: Valor de stock inválido.";
            }
        } else if ("eliminarProducto".equals(accion)) {
            try {
                int indice = Integer.parseInt(req.getParameter("indice"));
                resultado = gestor.eliminarProducto(indice);
            } catch (NumberFormatException e) {
                resultado = "ERROR: Índice de producto inválido.";
            }
        } else if ("eliminarPedido".equals(accion)) {
            try {
                int id = Integer.parseInt(req.getParameter("id"));
                resultado = gestor.eliminarPedido(id);
            } catch (NumberFormatException e) {
                resultado = "ERROR: ID de pedido inválido.";
            }
        } else if ("ordenar".equals(accion)) {
            resultado = gestor.ordenarPedidosAlfabeticamente();
        } else if ("crearUsuario".equals(accion)) {
            String nombre = req.getParameter("nombreCompleto");
            String correo = req.getParameter("correo");
            String telefono = req.getParameter("telefono");
            String password = req.getParameter("password");
            String rol = req.getParameter("rol");
            if (nombre == null || nombre.trim().isEmpty() || correo == null || correo.trim().isEmpty()) {
                resultado = "ERROR: Nombre y correo son obligatorios para registrar al usuario.";
            } else {
                usuarioDAO.registrarCuenta(nombre, correo, telefono,
                        (password != null && !password.trim().isEmpty()) ? password : "123456", rol);
                resultado = "Usuario '" + nombre.trim() + "' registrado con el rol de " + rol + ".";
            }
        } else if ("cambiarRolUsuario".equals(accion)) {
            try {
                int idUsuario = Integer.parseInt(req.getParameter("idUsuario"));
                String nuevoRol = req.getParameter("nuevoRol");
                usuarioDAO.cambiarRolUsuario(idUsuario, nuevoRol);
                resultado = "Rol de usuario actualizado a " + nuevoRol + ".";
            } catch (NumberFormatException e) {
                resultado = "ERROR: Usuario inválido.";
            }
        } else {
            resultado = "ERROR: Acción no reconocida.";
        }

        session.setAttribute("mensajeAdmin", resultado);
        resp.sendRedirect(req.getContextPath() + "/admin");
    }
}
