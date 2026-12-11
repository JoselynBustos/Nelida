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

@WebServlet(name = "LoginServlet", urlPatterns = {"/login", "/logout"})
public class LoginServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    private String rutaPorRol(HttpServletRequest req, Usuario u) {
        if (u != null && "Administrador".equalsIgnoreCase(u.getRol())) {
            return req.getContextPath() + "/admin";
        }
        if (u != null && "Cajero".equalsIgnoreCase(u.getRol())) {
            return req.getContextPath() + "/cajero";
        }
        return req.getContextPath() + "/cliente";
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/logout".equals(path)) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("usuarioActivo") != null) {
            Usuario activo = (Usuario) session.getAttribute("usuarioActivo");
            resp.sendRedirect(rutaPorRol(req, activo));
            return;
        }

        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String accion = req.getParameter("accion");

        Usuario usuario;
        if ("registro".equals(accion)) {
            String nombre = req.getParameter("nombreCompleto");
            String correo = req.getParameter("correo");
            String telefono = req.getParameter("telefono");
            String password = req.getParameter("password");
            String rol = req.getParameter("rol");

            if (nombre == null || nombre.trim().isEmpty()
                    || correo == null || correo.trim().isEmpty()
                    || password == null || password.trim().isEmpty()) {
                req.setAttribute("errorLogin", "Completa todos los campos obligatorios para crear tu cuenta.");
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }
            if (!correo.trim().toLowerCase().endsWith("@utez.edu.mx")) {
                req.setAttribute("errorLogin", "Solo se permite el registro con correo institucional (@utez.edu.mx).");
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }
            usuario = usuarioDAO.registrarCuenta(nombre, correo, telefono, password, rol);
        } else {
            String credencial = req.getParameter("credencial");
            String password = req.getParameter("password");
            if (credencial == null || !credencial.trim().toLowerCase().endsWith("@utez.edu.mx")) {
                req.setAttribute("errorLogin", "Solo se permite ingresar con correo institucional (@utez.edu.mx).");
                req.setAttribute("credencialPrevia", credencial);
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }
            usuario = usuarioDAO.autenticar(credencial, password);
            if (usuario == null) {
                req.setAttribute("errorLogin", "Por favor ingresa tu correo institucional y contraseña.");
                req.setAttribute("credencialPrevia", credencial);
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }
        }

        HttpSession session = req.getSession(true);
        session.setAttribute("usuarioActivo", usuario);
        session.setAttribute("rolActual", usuario.getRol());

        resp.sendRedirect(rutaPorRol(req, usuario));
    }
}
