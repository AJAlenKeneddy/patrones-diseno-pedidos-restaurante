package pe.utp.pedidos.comportamiento.state;

import pe.utp.pedidos.modelo.Pedido;

/**
 * Comportamiento por defecto: ninguna transición está permitida.
 * Cada estado concreto solo sobrescribe las transiciones que SÍ acepta.
 * <p>
 * // [Antipatrón evitado: Copy-Paste Programming] el "throw" de transición inválida está una vez.
 */
abstract class EstadoBase implements EstadoPedido {

    @Override
    public EstadoPedido avanzar(Pedido pedido) {
        throw new TransicionInvalidaException(nombre(), "avanzar");
    }

    @Override
    public EstadoPedido cancelar(Pedido pedido) {
        throw new TransicionInvalidaException(nombre(), "cancelar");
    }

    @Override
    public boolean admiteCambios() {
        return false;
    }

    @Override
    public boolean esFinal() {
        return false;
    }

    @Override
    public String toString() {
        return nombre();
    }
}
