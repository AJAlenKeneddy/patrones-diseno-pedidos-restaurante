package pe.utp.pedidos.comportamiento.state;

import pe.utp.pedidos.modelo.Pedido;

/**
 * Estado del pedido.
 * <p>
 * // [GoF-State] Cada estado concreto decide a qué estado se puede pasar. Pedido (Contexto)
 * delega en su estado actual en lugar de tener un switch gigante sobre un String/enum.
 * Las transiciones no permitidas lanzan {@link TransicionInvalidaException}.
 * // [SOLID-LSP] Todos los estados cumplen el mismo contrato: devuelven el siguiente estado o
 * lanzan TransicionInvalidaException; Pedido los trata igual.
 */
public interface EstadoPedido {

    String nombre();

    /** Devuelve el estado siguiente en el flujo normal. */
    EstadoPedido avanzar(Pedido pedido);

    /** Devuelve el estado Cancelado si la cancelación está permitida. */
    EstadoPedido cancelar(Pedido pedido);

    /** ¿Se pueden agregar productos, aplicar descuentos o pagar en este estado? */
    boolean admiteCambios();

    boolean esFinal();
}
