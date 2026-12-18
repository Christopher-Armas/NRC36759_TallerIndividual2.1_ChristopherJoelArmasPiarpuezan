package ec.edu.espe.apipedidos.model;

public class Pedido {

    public static final String APROBADO = "APROBADO";
    public static final String PENDIENTE = "PENDIENTE";

    private final Long id;
    private final String cliente;
    private final double total;
    private final String estado;

    public Pedido(Long id, String cliente, double total, String estado) {
        this.id = id;
        this.cliente = cliente;
        this.total = total;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public String getCliente() {
        return cliente;
    }

    public double getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }

    @Override
    public String toString() {
        return "Pedido{id=" + id + ", cliente='" + cliente + "', total=" + total + ", estado='" + estado + "'}";
    }
}
