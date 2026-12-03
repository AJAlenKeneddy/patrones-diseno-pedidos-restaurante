package pe.utp.pedidos.comportamiento.state;

import pe.utp.pedidos.modelo.Pedido;

/** // [GoF-State] El repartidor lleva el pedido: ya no se puede cancelar. */
public class EnCamino extends EstadoBase {

    public static final String NOMBRE = "En camino";

    @Override
    public String nombre() {
        return NOMBRE;
    }

    @Override
    public EstadoPedido avanzar(Pedido pedido) {
        return new Entregado();
    }
}
