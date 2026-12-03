package pe.utp.pedidos.modelo;

import java.math.BigDecimal;

/**
 * Abstracción de todo lo que se puede vender en el restaurante.
 * <p>
 * // [SOLID-DIP] El resto del sistema (Pedido, decoradores, fábricas) depende de esta interfaz,
 * nunca de Hamburguesa/Pizza/Bebida concretas.
 * // [GoF-Decorator] Es el "Componente" que envuelven los decoradores de extras.
 * // [SOLID-ISP] Solo expone lo que un cliente necesita: nombre, precio y descripción.
 */
public interface Producto {

    String nombre();

    /** Precio unitario en soles, con 2 decimales. */
    BigDecimal precio();

    /** Descripción legible, incluidos los extras si los tiene. */
    String descripcion();

    Categoria categoria();
}
