package pe.utp.pedidos.comportamiento.observer;

import pe.utp.pedidos.modelo.Cliente;
import pe.utp.pedidos.modelo.DatosEntrega;

/**
 * Datos que el Sujeto envía a los observadores (modelo "push"), inmutables.
 * Así los observadores no necesitan una referencia al Pedido completo (bajo acoplamiento).
 */
public record EventoPedido(String idPedido, Cliente cliente, DatosEntrega entrega,
        String estadoAnterior, String estadoNuevo) {

    public boolean pasoA(String estado) {
        return estadoNuevo.equals(estado);
    }
}
