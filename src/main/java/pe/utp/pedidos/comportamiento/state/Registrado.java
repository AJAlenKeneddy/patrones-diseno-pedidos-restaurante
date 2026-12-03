package pe.utp.pedidos.comportamiento.state;

import pe.utp.pedidos.modelo.Pedido;

/** // [GoF-State] Estado inicial: se puede editar, pagar y cancelar. Solo avanza si está pagado. */
public class Registrado extends EstadoBase {

    public static final String NOMBRE = "Registrado";

    @Override
    public String nombre() {
        return NOMBRE;
    }

    @Override
    public EstadoPedido avanzar(Pedido pedido) {
        if (!pedido.estaPagado()) {
            throw new TransicionInvalidaException(
                    "El pedido " + pedido.id() + " no puede pasar a cocina sin estar pagado");
        }
        return new EnPreparacion();
    }

    @Override
    public EstadoPedido cancelar(Pedido pedido) {
        return new Cancelado();
    }

    @Override
    public boolean admiteCambios() {
        return true;
    }
}
