package mx.edu.utez.puntocafe.dao;

import mx.edu.utez.puntocafe.bd.ConexionBD;
import mx.edu.utez.puntocafe.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    private static final List<Usuario> USUARIOS_MEMORIA = new ArrayList<>();
    private static int secuenciaId = 7;

    static {
        USUARIOS_MEMORIA.add(new Usuario(
                1,
                "David Alegría Rojas",
                "20243tn045@utez.edu.mx",
                "20243tn045",
                "123456",
                "777 234 8910",
                "4° Cuatrimestre • Grupo \"A\"",
                "Estudiante"
        ));
        USUARIOS_MEMORIA.add(new Usuario(
                2,
                "Joselyn Eunice Bustos Villasana",
                "20253ds021@utez.edu.mx",
                "20253ds021",
                "123456",
                "777 345 1290",
                "4° Cuatrimestre • Grupo \"A\"",
                "Estudiante"
        ));
        USUARIOS_MEMORIA.add(new Usuario(
                3,
                "Jimena Hernández Bautista",
                "jimena@utez.edu.mx",
                "20243tn046",
                "123456",
                "777 412 8899",
                "4° Cuatrimestre • Grupo \"A\"",
                "Estudiante"
        ));
        USUARIOS_MEMORIA.add(new Usuario(
                4,
                "Tania Martínez Ballesteros",
                "tania@utez.edu.mx",
                "20243tn047",
                "123456",
                "777 523 7711",
                "4° Cuatrimestre • Grupo \"A\"",
                "Estudiante"
        ));
        USUARIOS_MEMORIA.add(new Usuario(
                5,
                "Cajero PuntoCafé",
                "cajero@utez.edu.mx",
                "cajero",
                "123456",
                "777 100 2000",
                "Caja Principal • Turno Matutino",
                "Cajero"
        ));
        USUARIOS_MEMORIA.add(new Usuario(
                6,
                "Administrador PuntoCafé",
                "admin@utez.edu.mx",
                "admin",
                "123456",
                "777 100 3000",
                "Administración General • PuntoCafé",
                "Administrador"
        ));
    }

    public Usuario autenticar(String credencial, String password) {
        if (credencial == null || credencial.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            return null;
        }
        String cred = credencial.trim();
        String pass = password.trim();

        for (int i = 0; i < USUARIOS_MEMORIA.size(); i++) {
            Usuario u = USUARIOS_MEMORIA.get(i);
            if (u.getCorreo().equalsIgnoreCase(cred) || u.getMatricula().equalsIgnoreCase(cred)) {
                u.setPassword(pass);
                return u;
            }
        }

        String correoNuevo = cred.contains("@") ? cred : (cred + "@utez.edu.mx");
        String matriculaNueva = cred.contains("@") ? cred.substring(0, cred.indexOf('@')) : cred;
        String rolDetectado = "Estudiante";
        String areaDetectada = "4° Cuatrimestre • Grupo \"A\"";

        if (matriculaNueva.toLowerCase().contains("admin")) {
            rolDetectado = "Administrador";
            areaDetectada = "Administración General • PuntoCafé";
        } else if (matriculaNueva.toLowerCase().contains("cajero") || matriculaNueva.toLowerCase().contains("caja")) {
            rolDetectado = "Cajero";
            areaDetectada = "Caja Principal • Turno Matutino";
        }

        Usuario nuevo = new Usuario(
                secuenciaId++,
                matriculaNueva,
                correoNuevo,
                matriculaNueva,
                pass,
                "777 000 0000",
                areaDetectada,
                rolDetectado
        );
        USUARIOS_MEMORIA.add(nuevo);
        guardarNuevoEnBD(nuevo);
        return nuevo;
    }

    public Usuario registrarCuenta(String nombreCompleto, String correo,
                                   String telefono, String password, String rolSeleccionado) {
        String correoLimpio = correo.trim();
        String matricula = correoLimpio.contains("@")
                ? correoLimpio.substring(0, correoLimpio.indexOf('@'))
                : correoLimpio;

        String rolFinal = "Estudiante";
        String areaFinal = "4° Cuatrimestre • Grupo \"A\"";
        if ("Administrador".equalsIgnoreCase(rolSeleccionado)) {
            rolFinal = "Administrador";
            areaFinal = "Administración General • PuntoCafé";
        } else if ("Cajero".equalsIgnoreCase(rolSeleccionado)) {
            rolFinal = "Cajero";
            areaFinal = "Caja Principal • Turno Matutino";
        }

        for (int i = 0; i < USUARIOS_MEMORIA.size(); i++) {
            Usuario existente = USUARIOS_MEMORIA.get(i);
            if (existente.getCorreo().equalsIgnoreCase(correoLimpio)
                    || existente.getMatricula().equalsIgnoreCase(matricula)) {
                existente.setNombreCompleto(nombreCompleto.trim());
                existente.setCorreo(correoLimpio);
                existente.setTelefono(telefono != null && !telefono.trim().isEmpty() ? telefono.trim() : "777 000 0000");
                existente.setPassword(password.trim());
                existente.setRol(rolFinal);
                existente.setGradoGrupo(areaFinal);
                return existente;
            }
        }

        Usuario nuevo = new Usuario(
                secuenciaId++,
                nombreCompleto.trim(),
                correoLimpio,
                matricula,
                password.trim(),
                telefono != null && !telefono.trim().isEmpty() ? telefono.trim() : "777 000 0000",
                areaFinal,
                rolFinal
        );
        USUARIOS_MEMORIA.add(nuevo);
        guardarNuevoEnBD(nuevo);
        return nuevo;
    }

    public List<Usuario> listarUsuarios() {
        return new ArrayList<>(USUARIOS_MEMORIA);
    }

    public boolean cambiarRolUsuario(int idUsuario, String nuevoRol) {
        for (int i = 0; i < USUARIOS_MEMORIA.size(); i++) {
            Usuario u = USUARIOS_MEMORIA.get(i);
            if (u.getId() == idUsuario) {
                u.setRol(nuevoRol);
                if ("Administrador".equalsIgnoreCase(nuevoRol)) {
                    u.setGradoGrupo("Administración General • PuntoCafé");
                } else if ("Cajero".equalsIgnoreCase(nuevoRol)) {
                    u.setGradoGrupo("Caja Principal • Turno Matutino");
                } else {
                    u.setGradoGrupo("4° Cuatrimestre • Grupo \"A\"");
                }
                return true;
            }
        }
        return false;
    }

    public boolean actualizarPerfil(Usuario usuario, String nuevoNombre, String nuevoCorreo,
                                    String nuevoTelefono, String nuevaPassword) {
        if (usuario == null) {
            return false;
        }

        usuario.setNombreCompleto(nuevoNombre.trim());
        usuario.setCorreo(nuevoCorreo.trim());
        usuario.setTelefono(nuevoTelefono != null ? nuevoTelefono.trim() : "");
        if (nuevaPassword != null && !nuevaPassword.trim().isEmpty()) {
            usuario.setPassword(nuevaPassword.trim());
        }

        for (int i = 0; i < USUARIOS_MEMORIA.size(); i++) {
            if (USUARIOS_MEMORIA.get(i).getId() == usuario.getId()) {
                USUARIOS_MEMORIA.set(i, usuario);
                break;
            }
        }

        if (ConexionBD.estaHabilitada()) {
            String sql = "UPDATE USUARIOS_CAFE SET NOMBRE_COMPLETO = ?, CORREO = ?, TELEFONO = ?, PASSWORD = ? WHERE ID_USUARIO = ?";
            try (Connection con = ConexionBD.obtenerConexion();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, usuario.getNombreCompleto());
                ps.setString(2, usuario.getCorreo());
                ps.setString(3, usuario.getTelefono());
                ps.setString(4, usuario.getPassword());
                ps.setInt(5, usuario.getId());
                ps.executeUpdate();
            } catch (Exception ignored) {
            }
        }

        return true;
    }

    private void guardarNuevoEnBD(Usuario u) {
        if (!ConexionBD.estaHabilitada()) {
            return;
        }
        String sql = "INSERT INTO USUARIOS_CAFE (NOMBRE_COMPLETO, CORREO, MATRICULA, PASSWORD, TELEFONO, GRADO_GRUPO, ROL) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombreCompleto());
            ps.setString(2, u.getCorreo());
            ps.setString(3, u.getMatricula());
            ps.setString(4, u.getPassword());
            ps.setString(5, u.getTelefono());
            ps.setString(6, u.getGradoGrupo());
            ps.setString(7, u.getRol());
            ps.executeUpdate();
        } catch (Exception ignored) {
        }
    }
}
