package pe.utp.pedidos.creacional;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import pe.utp.pedidos.modelo.Producto;

/**
 * Creador abstracto del patrón Factory Method.
 * <p>
 * // [GoF-FactoryMethod] {@link #crear(String)} define el algoritmo común (normalizar, validar,
 * buscar en la carta) y delega en el método fábrica {@link #instanciar(ItemCarta)} la decisión
 * de qué clase concreta se crea. Cada subclase (HamburguesaFactory, PizzaFactory, BebidaFactory)
 * decide su producto.
 * // [SOLID-OCP] Nueva categoría = nueva subclase de ProductoFactory; no se toca esta clase
 * ni se agrega un if/else en ningún lado.
 */
public abstract class ProductoFactory {

    /** Entrada de la carta: nombre comercial y precio. */
    public record ItemCarta(String nombre, BigDecimal precio) {
    }

    /** Operación plantilla que usan los clientes. */
    public final Producto crear(String variante) {
        Objects.requireNonNull(variante, "variante");
        String clave = variante.trim().toLowerCase(Locale.ROOT);
        ItemCarta item = carta().get(clave);
        if (item == null) {
            throw new ProductoNoDisponibleException(variante, variantes());
        }
        return instanciar(item);
    }

    public Set<String> variantes() {
        return carta().keySet();
    }

    /** Carta de esta categoría: variante → (nombre, precio). */
    protected abstract Map<String, ItemCarta> carta();

    /** // [GoF-FactoryMethod] El método fábrica: la subclase decide la clase concreta. */
    protected abstract Producto instanciar(ItemCarta item);
}
