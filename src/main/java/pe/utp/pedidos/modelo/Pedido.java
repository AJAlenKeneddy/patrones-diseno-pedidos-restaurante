package pe.utp.pedidos.modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Pedido de un cliente.
 * <p>
 * // [SOLID-SRP] Pedido solo gestiona sus líneas y sus totales. El cobro (ServicioPago), la
 * persistencia (RepositorioPedidos) y el envío de avisos (observadores) están en otras clases.
 * // [GRASP-Creador] Pedido crea sus LineaPedido porque las contiene y las agrega.
 * // [GRASP-Experto] Pedido calcula su subtotal porque conoce todas sus líneas.
 */
public class Pedido {

    private final String id;
    private final Cliente cliente;
    private final DatosEntrega entrega;
    private final List<LineaPedido> lineas = new ArrayList<>();

    public Pedido(String id, Cliente cliente, DatosEntrega entrega) {
        this.id = Objects.requireNonNull(id, "id");
        this.cliente = Objects.requireNonNull(cliente, "cliente");
        this.entrega = Objects.requireNonNull(entrega, "entrega");
    }

    // [GRASP-Creador]
    public LineaPedido agregar(Producto producto, int cantidad) {
        LineaPedido linea = new LineaPedido(producto, cantidad);
        lineas.add(linea);
        return linea;
    }

    // [GRASP-Experto]
    public BigDecimal subtotal() {
        return lineas.stream()
                .map(LineaPedido::importe)
                .reduce(Montos.CERO, BigDecimal::add);
    }

    public BigDecimal total() {
        return Montos.redondear(subtotal().add(entrega.costoEnvio()));
    }

    public String id() {
        return id;
    }

    public Cliente cliente() {
        return cliente;
    }

    public DatosEntrega entrega() {
        return entrega;
    }

    public List<LineaPedido> lineas() {
        return Collections.unmodifiableList(lineas);
    }
}
