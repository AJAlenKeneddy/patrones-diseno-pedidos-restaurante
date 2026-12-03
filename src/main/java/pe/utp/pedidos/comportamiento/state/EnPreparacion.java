package pe.utp.pedidos.comportamiento.state;

import pe.utp.pedidos.modelo.Pedido;

/**
 * // [GoF-State] En cocina. Si es delivery pasa a "En camino"; si es recojo en tienda se entrega
 * directamente. La regla vive en el estado, no en un if del controlador.
 */
public class EnPreparacion extends EstadoBase {

    public static final String NOMBRE = "En preparación";

    @Override
    public String nombre() {
        return NOMBRE;
    }

    @Override
    public EstadoPedido avanzar(Pedido pedido) {
        return pedido.entrega().esDelivery() ? new EnCamino() : new Entregado();
    }

    @Override
    public EstadoPedido cancelar(Pedido pedido) {
        return new Cancelado();
    }
}
