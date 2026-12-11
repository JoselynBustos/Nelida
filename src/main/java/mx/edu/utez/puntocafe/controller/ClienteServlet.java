package mx.edu.utez.puntocafe.controller;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.puntocafe.model.Pedido;
import mx.edu.utez.puntocafe.model.Usuario;
import mx.edu.utez.puntocafe.service.GestorCafeteria;

import java.io.IOException;

@WebServlet(name = "ClienteServlet", urlPatterns = {"/cliente"})
public class ClienteServlet extends HttpServlet {

    private static final String ATTR_GESTOR = "GESTOR_PUNTO_CAFE";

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

        Usuario usuario = (Usuario) session.getAttribute("usuarioActivo");
        GestorCafeteria gestor = obtenerGestor(req);

        String editarIdParam = req.getParameter("editarId");
        if (editarIdParam != null && !editarIdParam.trim().isEmpty()) {
            try {
                int idEditar = Integer.parseInt(editarIdParam.trim());
                Pedido pedidoEditar = gestor.buscarPorId(idEditar);
                if (pedidoEditar != null) {
                    if (pedidoEditar.perteneceAUsuario(usuario)) {
                        req.setAttribute("pedidoEditar", pedidoEditar);
                    } else {
                        session.setAttribute("mensajeCliente", "ERROR: Solo puedes modificar tus propios pedidos.");
                        resp.sendRedirect(req.getContextPath() + "/cliente");
                        return;
                    }
                }
            } catch (NumberFormatException ignored) {
            }
        }

        String orden = req.getParameter("orden");
        if ("precio".equals(orden)) {
            req.setAttribute("itemsMenu", gestor.getItemsMenuOrdenadosPorPrecio());
            req.setAttribute("ordenPrecioActivo", true);
        } else {
            req.setAttribute("itemsMenu", gestor.getItemsMenu());
            req.setAttribute("ordenPrecioActivo", false);
        }
        req.setAttribute("filaAtencion", gestor.getFilaAtencion());
        req.setAttribute("listaPedidos", gestor.getListaPedidos());
        req.setAttribute("clientesEsperando", gestor.getClientesEsperando());
        req.setAttribute("ultimoPropioEnPila", gestor.getUltimoPropioEnPila(usuario));

        req.getRequestDispatcher("/WEB-INF/views/cliente.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("usuarioActivo") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        Usuario usuario = (Usuario) session.getAttribute("usuarioActivo");
        GestorCafeteria gestor = obtenerGestor(req);

        String accion = req.getParameter("accion");
        if (accion == null || accion.trim().isEmpty()) {
            accion = "registrar";
        }

        String resultado;

        if ("modificar".equals(accion)) {
            try {
                int id = Integer.parseInt(req.getParameter("id"));
                String[] productos = req.getParameterValues("producto");
                String[] cantidades = req.getParameterValues("cantidad");
                resultado = gestor.modificarPedidoMultiple(id, usuario, true, usuario.getNombreCompleto(), productos, cantidades);
            } catch (NumberFormatException e) {
                resultado = "ERROR: ID de turno inválido.";
            }
        } else if ("eliminar".equals(accion)) {
            try {
                int id = Integer.parseInt(req.getParameter("id"));
                resultado = gestor.eliminarPedidoPorCliente(id, usuario);
            } catch (NumberFormatException e) {
                resultado = "ERROR: ID de turno inválido.";
            }
        } else if ("deshacer".equals(accion)) {
            resultado = gestor.deshacerUltimoPedidoPorCliente(usuario);
        } else {
            String[] productos = req.getParameterValues("producto");
            String[] cantidades = req.getParameterValues("cantidad");
            resultado = gestor.registrarPedidoMultiple(usuario, usuario.getNombreCompleto(), productos, cantidades);
        }

        session.setAttribute("mensajeCliente", resultado);
        resp.sendRedirect(req.getContextPath() + "/cliente");
    }
}
