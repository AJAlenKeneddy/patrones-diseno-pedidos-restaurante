package pe.utp.pedidos.creacional;

import java.math.BigDecimal;
import java.util.Objects;

import pe.utp.pedidos.modelo.Cliente;
import pe.utp.pedidos.modelo.DatosEntrega;
import pe.utp.pedidos.modelo.Montos;
import pe.utp.pedidos.modelo.Pedido;

/**
 * Construye un Pedido paso a paso; solo id y cliente son obligatorios.
 * <p>
 * // [GoF-Builder] Evita el "constructor telescópico" new Pedido(id, cliente, dir, ref, notas,
 * delivery, ...) con muchos null. Cada dato opcional tiene un método con nombre.
 * También resuelve los valores por defecto (recojo en tienda, costo de delivery).
 */
public class PedidoBuilder {

    static final String RECOJO_EN_TIENDA = "Recojo en tienda";

    private final String id;
    private final Cliente cliente;
    private final BigDecimal costoDelivery;
    private String direccion;
    private String referencia;
    private String notas;

    private PedidoBuilder(String id, Cliente cliente, BigDecimal costoDelivery) {
        this.id = Objects.requireNonNull(id, "id");
        this.cliente = Objects.requireNonNull(cliente, "cliente");
        this.costoDelivery = costoDelivery;
    }

    /** Usa el costo de delivery de la configuración global. */
    public static PedidoBuilder nuevo(String id, Cliente cliente) {
        return new PedidoBuilder(id, cliente, ConfiguracionRestaurante.INSTANCIA.costoDelivery());
    }

    public PedidoBuilder paraDelivery(String direccion) {
        this.direccion = Objects.requireNonNull(direccion, "direccion");
        return this;
    }

    public PedidoBuilder conReferencia(String referencia) {
        this.referencia = referencia;
        return this;
    }

    public PedidoBuilder conNotas(String notas) {
        this.notas = notas;
        return this;
    }

    public Pedido build() {
        boolean esDelivery = direccion != null;
        DatosEntrega entrega = new DatosEntrega(
                esDelivery ? direccion : RECOJO_EN_TIENDA,
                referencia,
                notas,
                esDelivery ? costoDelivery : Montos.CERO);
        return new Pedido(id, cliente, entrega);
    }
}
