package pe.utp.pedidos.estructural.adapter;

import java.math.BigDecimal;

/**
 * Interfaz PROPIA del sistema para cobrar un pedido. Es el "Target" del Adapter.
 * <p>
 * // [GoF-Adapter] YapeAdapter y TarjetaAdapter la implementan traduciendo a APIs externas
 * con firmas incompatibles.
 * // [SOLID-ISP] Interfaz pequeña: solo cobrar y nombre del medio.
 * // [SOLID-DIP] ServicioPago depende de esta abstracción, no de Yape ni de Niubiz.
 */
public interface PasarelaPago {

    ResultadoPago cobrar(String idPedido, BigDecimal monto);

    String nombre();
}
