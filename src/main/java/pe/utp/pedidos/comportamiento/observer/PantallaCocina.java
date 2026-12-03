package pe.utp.pedidos.comportamiento.observer;

import java.util.Objects;
import java.util.function.Consumer;

import pe.utp.pedidos.comportamiento.state.Cancelado;
import pe.utp.pedidos.comportamiento.state.EnPreparacion;

/** // [GoF-Observer] Observador concreto: a cocina solo le interesa empezar o detener un pedido. */
public class PantallaCocina implements ObservadorPedido {

    private final Consumer<String> salida;

    public PantallaCocina(Consumer<String> salida) {
        this.salida = Objects.requireNonNull(salida, "salida");
    }

    @Override
    public void actualizar(EventoPedido evento) {
        if (evento.pasoA(EnPreparacion.NOMBRE)) {
            String notas = evento.entrega().notas().isBlank() ? "" : " | Notas: " + evento.entrega().notas();
            salida.accept("   [COCINA] Preparar pedido " + evento.idPedido() + notas);
        } else if (evento.pasoA(Cancelado.NOMBRE) && EnPreparacion.NOMBRE.equals(evento.estadoAnterior())) {
            salida.accept("   [COCINA] DETENER pedido " + evento.idPedido() + " (cancelado)");
        }
    }
}
