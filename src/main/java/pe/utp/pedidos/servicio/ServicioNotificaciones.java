package pe.utp.pedidos.servicio;

import java.util.List;

import pe.utp.pedidos.comportamiento.observer.ObservadorPedido;
import pe.utp.pedidos.modelo.Pedido;

/**
 * Suscribe a cada pedido nuevo los observadores configurados (cliente, cocina, repartidor...).
 * <p>
 * // [GRASP-FabricacionPura] Ni Pedido ni el controlador deberían saber qué observadores concretos
 * existen; esta clase concentra esa decisión.
 * // [SOLID-OCP] Agregar un observador nuevo (p. ej. EmailCliente) = pasarlo en la lista al armar
 * la aplicación; no se modifica Pedido, el controlador ni esta clase.
 */
public class ServicioNotificaciones {

    private final List<ObservadorPedido> suscriptores;

    public ServicioNotificaciones(List<ObservadorPedido> suscriptores) {
        this.suscriptores = List.copyOf(suscriptores);
    }

    public void suscribir(Pedido pedido) {
        suscriptores.forEach(pedido::agregarObservador);
    }
}
