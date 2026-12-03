package pe.utp.pedidos.comportamiento.observer;

/**
 * Interesado en los cambios de estado de un pedido.
 * <p>
 * // [GoF-Observer] Pedido (Sujeto) avisa a todos sus observadores sin conocer sus clases concretas.
 * // [SOLID-ISP] Un solo método: cada observador implementa solo lo que necesita.
 */
@FunctionalInterface
public interface ObservadorPedido {

    void actualizar(EventoPedido evento);
}
