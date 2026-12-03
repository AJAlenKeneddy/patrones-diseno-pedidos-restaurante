package pe.utp.pedidos.comportamiento.observer;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * // [GoF-Observer] Observador concreto: avisa al cliente (simula un SMS/WhatsApp) en cada cambio.
 * La salida se inyecta (Consumer) para poder verificarla en las pruebas.
 */
public class NotificadorCliente implements ObservadorPedido {

    private final Consumer<String> salida;

    public NotificadorCliente(Consumer<String> salida) {
        this.salida = Objects.requireNonNull(salida, "salida");
    }

    @Override
    public void actualizar(EventoPedido evento) {
        salida.accept("   [SMS a " + evento.cliente().celular() + "] Hola " + evento.cliente().nombre()
                + ", tu pedido " + evento.idPedido() + " pasó a: " + evento.estadoNuevo());
    }
}
