package pe.utp.pedidos.comportamiento.observer;

import java.util.Objects;
import java.util.function.Consumer;

import pe.utp.pedidos.comportamiento.state.EnCamino;
import pe.utp.pedidos.comportamiento.state.Entregado;

/** // [GoF-Observer] Observador concreto: al repartidor le interesa la salida y la entrega del delivery. */
public class AppRepartidor implements ObservadorPedido {

    private final Consumer<String> salida;

    public AppRepartidor(Consumer<String> salida) {
        this.salida = Objects.requireNonNull(salida, "salida");
    }

    @Override
    public void actualizar(EventoPedido evento) {
        if (!evento.entrega().esDelivery()) {
            return;
        }
        if (evento.pasoA(EnCamino.NOMBRE)) {
            String referencia = evento.entrega().referencia().isBlank() ? "" : " (" + evento.entrega().referencia() + ")";
            salida.accept("   [APP REPARTIDOR] Llevar " + evento.idPedido() + " a "
                    + evento.entrega().direccion() + referencia);
        } else if (evento.pasoA(Entregado.NOMBRE)) {
            salida.accept("   [APP REPARTIDOR] Entrega de " + evento.idPedido() + " confirmada. Ruta cerrada.");
        }
    }
}
