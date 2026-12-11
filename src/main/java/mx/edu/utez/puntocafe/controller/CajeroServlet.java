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
import java.util.List;

@WebServlet(name = "CajeroServlet", urlPatterns = {"/cajero"})
public class CajeroServlet extends HttpServlet {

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

        GestorCafeteria gestor = obtenerGestor(req);

        String editarIdParam = req.getParameter("editarId");
        if (editarIdParam != null && !editarIdParam.trim().isEmpty()) {
            try {
                int idEditar = Integer.parseInt(editarIdParam.trim());
                Pedido pedidoEditar = gestor.buscarPorId(idEditar);
                req.setAttribute("pedidoEditar", pedidoEditar);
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
        req.setAttribute("siguienteEnFila", gestor.getSiguienteEnFila());
        req.setAttribute("ultimoEnPila", gestor.getUltimoEnPila());
        req.setAttribute("clientesEsperando", gestor.getClientesEsperando());
        req.setAttribute("totalVendidoDia", gestor.getTotalVendidoDia());
        req.setAttribute("pedidosAtendidosDia", gestor.getPedidosAtendidosDia());

        req.getRequestDispatcher("/WEB-INF/views/cajero.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("usuarioActivo") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        Usuario cajeroActivo = (Usuario) session.getAttribute("usuarioActivo");
        GestorCafeteria gestor = obtenerGestor(req);
        String accion = req.getParameter("accion");
        String resultado;

        if ("atender".equals(accion)) {
            resultado = gestor.atenderSiguiente();
        } else if ("cobrarId".equals(accion)) {
            try {
                int id = Integer.parseInt(req.getParameter("id"));
                resultado = gestor.cobrarPedidoPorId(id);
            } catch (NumberFormatException e) {
                resultado = "ERROR: ID de turno inválido.";
            }
        } else if ("registrar".equals(accion)) {
            String nombre = req.getParameter("nombreCliente");
            String[] productos = req.getParameterValues("producto");
            String[] cantidades = req.getParameterValues("cantidad");
            resultado = gestor.registrarPedidoMultiple(cajeroActivo, nombre, productos, cantidades);
        } else if ("modificar".equals(accion)) {
            try {
                int id = Integer.parseInt(req.getParameter("id"));
                String nombre = req.getParameter("nombreCliente");
                String[] productos = req.getParameterValues("producto");
                String[] cantidades = req.getParameterValues("cantidad");
                resultado = gestor.modificarPedidoMultiple(id, cajeroActivo, false, nombre, productos, cantidades);
            } catch (NumberFormatException e) {
                resultado = "ERROR: ID de pedido inválido.";
            }
        } else if ("eliminar".equals(accion)) {
            try {
                int id = Integer.parseInt(req.getParameter("id"));
                resultado = gestor.eliminarPedido(id);
            } catch (NumberFormatException e) {
                resultado = "ERROR: ID de pedido inválido.";
            }
        } else if ("deshacer".equals(accion)) {
            resultado = gestor.deshacerUltimoPedido();
        } else if ("ordenar".equals(accion)) {
            resultado = gestor.ordenarPedidosAlfabeticamente();
        } else {
            resultado = "ERROR: Acción no reconocida.";
        }

        session.setAttribute("mensajeCajero", resultado);
        resp.sendRedirect(req.getContextPath() + "/cajero");
    }
}
