package pe.utp.pedidos.comportamiento.strategy;

import java.math.BigDecimal;

/**
 * Política de descuento intercambiable.
 * <p>
 * // [GoF-Strategy] Pedido delega el cálculo del descuento en la estrategia que tenga asignada.
 * // [SOLID-OCP] Nueva promoción = nueva clase que implementa esta interfaz; Pedido no se modifica.
 * // [SOLID-ISP] Solo recibe el subtotal: la estrategia no necesita conocer todo el Pedido.
 */
public interface EstrategiaDescuento {

    /** Monto a descontar (nunca negativo) para el subtotal dado. */
    BigDecimal calcular(BigDecimal subtotal);

    String descripcion();
}
