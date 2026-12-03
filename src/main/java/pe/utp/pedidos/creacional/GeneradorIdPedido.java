package pe.utp.pedidos.creacional;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Genera identificadores únicos de pedido (PED-0001, PED-0002, ...).
 * <p>
 * // [GoF-Singleton] Debe existir un único contador en toda la aplicación; si hubiera dos,
 * se repetirían ids. Variante "Initialization-on-demand holder": la JVM garantiza que la clase
 * Holder se inicializa una sola vez y de forma segura entre hilos, sin synchronized.
 * El contador es un AtomicInteger, así que {@link #siguiente()} también es thread-safe.
 * // [SOLID-DIP] Implementa Supplier&lt;String&gt;: el controlador recibe un Supplier por
 * constructor y no queda atado al Singleton (en las pruebas se le pasa otro).
 */
public final class GeneradorIdPedido implements Supplier<String> {

    private static final String FORMATO = "PED-%04d";

    private final AtomicInteger contador = new AtomicInteger();

    private GeneradorIdPedido() {
    }

    private static final class Holder {
        private static final GeneradorIdPedido INSTANCIA = new GeneradorIdPedido();
    }

    public static GeneradorIdPedido getInstancia() {
        return Holder.INSTANCIA;
    }

    public String siguiente() {
        return String.format(FORMATO, contador.incrementAndGet());
    }

    @Override
    public String get() {
        return siguiente();
    }
}
