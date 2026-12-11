package mx.edu.utez.puntocafe.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Pedido implements Comparable<Pedido>, Serializable {

    public static final double precioProducto = 32.50;

    private int id;
    private int idUsuario;
    private String correoUsuario;
    private String nombreCliente;
    private String producto;
    private String categoria;
    private double precio;
    private String estado;
    private String hora;
    private List<DetallePedido> detalles = new ArrayList<>();

    public Pedido() {
    }

    public Pedido(int id, String nombreCliente, String producto, String categoria, double precio, String estado, String hora) {
        this(id, 0, "", nombreCliente, producto, categoria, precio, estado, hora);
    }

    public Pedido(int id, int idUsuario, String correoUsuario, String nombreCliente,
                  String producto, String categoria, double precio, String estado, String hora) {
        this.id = id;
        this.idUsuario = idUsuario;
        this.correoUsuario = correoUsuario != null ? correoUsuario : "";
        this.nombreCliente = nombreCliente;
        this.producto = producto;
        this.categoria = categoria;
        this.precio = precio;
        this.estado = estado;
        this.hora = hora;
        if (producto != null && !producto.isEmpty()) {
            this.detalles.add(new DetallePedido(producto, categoria, 1, precio));
        }
    }

    public void setDetalles(List<DetallePedido> nuevosDetalles) {
        this.detalles = new ArrayList<>();
        if (nuevosDetalles != null) {
            this.detalles.addAll(nuevosDetalles);
        }
        recalcularResumen();
    }

    public List<DetallePedido> getDetalles() {
        return detalles;
    }

    public void recalcularResumen() {
        if (detalles == null || detalles.isEmpty()) {
            return;
        }
        StringBuilder sbProd = new StringBuilder();
        double suma = 0.0;
        String catPrincipal = detalles.get(0).getCategoria();

        for (int i = 0; i < detalles.size(); i++) {
            DetallePedido d = detalles.get(i);
            if (i > 0) {
                sbProd.append(" + ");
            }
            if (d.getCantidad() > 1) {
                sbProd.append(d.getCantidad()).append("x ").append(d.getProducto());
            } else {
                sbProd.append(d.getProducto());
            }
            suma += d.getSubtotal();
        }
        this.producto = sbProd.toString();
        this.precio = suma;
        this.categoria = detalles.size() > 1 ? "Combo / Varios" : catPrincipal;
    }

    public boolean perteneceAUsuario(Usuario u) {
        if (u == null) {
            return false;
        }
        if (this.idUsuario > 0 && this.idUsuario == u.getId()) {
            return true;
        }
        if (this.correoUsuario != null && !this.correoUsuario.isEmpty()
                && u.getCorreo() != null && this.correoUsuario.equalsIgnoreCase(u.getCorreo())) {
            return true;
        }
        if (this.nombreCliente != null && u.getNombreCompleto() != null) {
            String nomPedido = this.nombreCliente.trim().toLowerCase();
            String nomUsuario = u.getNombreCompleto().trim().toLowerCase();
            if (nomPedido.equals(nomUsuario)) {
                return true;
            }

            String[] partesPedido = nomPedido.split("\\s+");
            String[] partesUsuario = nomUsuario.split("\\s+");
            if (partesPedido.length > 0 && partesUsuario.length > 0
                    && partesPedido[0].equals(partesUsuario[0])) {
                return true;
            }
        }
        return false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getCorreoUsuario() {
        return correoUsuario;
    }

    public void setCorreoUsuario(String correoUsuario) {
        this.correoUsuario = correoUsuario;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        this.producto = producto;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }

    @Override
    public int compareTo(Pedido otro) {
        if (this.nombreCliente == null || otro.nombreCliente == null) {
            return 0;
        }
        int cmp = this.nombreCliente.compareToIgnoreCase(otro.nombreCliente);
        if (cmp != 0) {
            return cmp;
        }
        return Integer.compare(this.id, otro.id);
    }

    @Override
    public String toString() {
        return "#" + id + " " + nombreCliente + " - " + producto + " ($" + String.format("%.2f", precio) + ") [" + estado + "]";
    }
}
