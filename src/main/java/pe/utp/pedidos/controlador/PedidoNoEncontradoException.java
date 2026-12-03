package pe.utp.pedidos.controlador;

/** Se lanza cuando un evento del sistema hace referencia a un pedido que no existe. */
public class PedidoNoEncontradoException extends RuntimeException {

    public PedidoNoEncontradoException(String id) {
        super("No existe el pedido " + id);
    }
}
