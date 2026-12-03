package pe.utp.pedidos.comportamiento.state;

/** Se lanza cuando se intenta una transición que el estado actual no permite. */
public class TransicionInvalidaException extends RuntimeException {

    public TransicionInvalidaException(String estadoActual, String accion) {
        super("No se puede '" + accion + "' un pedido en estado " + estadoActual);
    }

    public TransicionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
