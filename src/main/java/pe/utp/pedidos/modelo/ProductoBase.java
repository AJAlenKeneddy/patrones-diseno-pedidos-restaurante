package pe.utp.pedidos.modelo;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Implementación común de los productos de la carta.
 * <p>
 * // [Antipatrón evitado: Copy-Paste Programming] nombre/precio/validación viven aquí una sola vez;
 * las subclases solo fijan su categoría.
 */
public abstract class ProductoBase implements Producto {

    private final String nombre;
    private final BigDecimal precio;

    protected ProductoBase(String nombre, BigDecimal precio) {
        this.nombre = Objects.requireNonNull(nombre, "nombre");
        this.precio = Montos.validarNoNegativo(precio);
    }

    @Override
    public String nombre() {
        return nombre;
    }

    @Override
    public BigDecimal precio() {
        return precio;
    }

    @Override
    public String descripcion() {
        return nombre;
    }

    @Override
    public String toString() {
        return descripcion() + " (" + Montos.formato(precio()) + ")";
    }
}
