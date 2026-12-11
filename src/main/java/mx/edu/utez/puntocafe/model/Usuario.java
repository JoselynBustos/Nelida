package mx.edu.utez.puntocafe.model;

import java.io.Serializable;

public class Usuario implements Serializable {

    private int id;
    private String nombreCompleto;
    private String correo;
    private String matricula;
    private String password;
    private String telefono;
    private String gradoGrupo;
    private String rol;

    public Usuario() {
    }

    public Usuario(int id, String nombreCompleto, String correo, String matricula,
                   String password, String telefono, String gradoGrupo, String rol) {
        this.id = id;
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.matricula = matricula;
        this.password = password;
        this.telefono = telefono;
        this.gradoGrupo = gradoGrupo;
        this.rol = rol;
    }

    public String getIniciales() {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            return "US";
        }
        String[] partes = nombreCompleto.trim().split("\\s+");
        if (partes.length == 1) {
            return partes[0].substring(0, Math.min(2, partes[0].length())).toUpperCase();
        }
        return ("" + partes[0].charAt(0) + partes[1].charAt(0)).toUpperCase();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getGradoGrupo() {
        return gradoGrupo;
    }

    public void setGradoGrupo(String gradoGrupo) {
        this.gradoGrupo = gradoGrupo;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
