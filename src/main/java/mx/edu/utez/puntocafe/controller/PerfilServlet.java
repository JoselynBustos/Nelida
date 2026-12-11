package mx.edu.utez.puntocafe.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.puntocafe.dao.UsuarioDAO;
import mx.edu.utez.puntocafe.model.Usuario;

import java.io.IOException;

@WebServlet(name = "PerfilServlet", urlPatterns = {"/perfil"})
public class PerfilServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("usuarioActivo") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        req.getRequestDispatcher("/WEB-INF/views/perfil.jsp").forward(req, resp);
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

        String nombreCompleto = req.getParameter("nombreCompleto");
        String correo = req.getParameter("correo");
        String telefono = req.getParameter("telefono");
        String passwordActual = req.getParameter("passwordActual");
        String passwordNueva = req.getParameter("passwordNueva");

        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()
                || correo == null || correo.trim().isEmpty()) {
            session.setAttribute("errorPerfil", "El nombre completo y el correo institucional son obligatorios.");
            resp.sendRedirect(req.getContextPath() + "/perfil");
            return;
        }

        String nuevaPassFinal = null;
        if (passwordNueva != null && !passwordNueva.trim().isEmpty()) {
            if (passwordActual == null || !passwordActual.equals(usuario.getPassword())) {
                session.setAttribute("errorPerfil", "La contraseña actual ingresada no es correcta.");
                resp.sendRedirect(req.getContextPath() + "/perfil");
                return;
            }
            if (passwordNueva.trim().length() < 6) {
                session.setAttribute("errorPerfil", "La nueva contraseña debe tener mínimo 6 caracteres.");
                resp.sendRedirect(req.getContextPath() + "/perfil");
                return;
            }
            nuevaPassFinal = passwordNueva.trim();
        }

        usuarioDAO.actualizarPerfil(usuario, nombreCompleto, correo, telefono, nuevaPassFinal);
        session.setAttribute("usuarioActivo", usuario);
        session.setAttribute("exitoPerfil", "Los cambios en tu perfil se guardaron correctamente.");

        resp.sendRedirect(req.getContextPath() + "/perfil");
    }
}
