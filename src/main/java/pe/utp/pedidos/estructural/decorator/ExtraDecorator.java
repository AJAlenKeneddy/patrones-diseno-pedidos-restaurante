package pe.utp.pedidos.estructural.decorator;

import java.math.BigDecimal;
import java.util.Objects;

import pe.utp.pedidos.modelo.Categoria;
import pe.utp.pedidos.modelo.Montos;
import pe.utp.pedidos.modelo.Producto;

/**
 * Decorador base para los extras de un producto.
 * <p>
 * // [GoF-Decorator] Implementa Producto y además envuelve otro Producto. Cada extra suma su costo
 * y su descripción al producto envuelto, así se combinan en tiempo de ejecución
 * (Clásica + queso + tocino + combo) sin crear una subclase por combinación.
 * // [SOLID-LSP] Un producto decorado se usa en cualquier lugar donde se espera un Producto
 * (LineaPedido, Pedido, ServicioPago) y respeta su contrato: precio no negativo y misma categoría.
 * // [SOLID-OCP] Nuevo extra = nueva subclase; no se modifica Hamburguesa ni los otros extras.
 */
public abstract class ExtraDecorator implements Producto {

    private final Producto envuelto;

    protected ExtraDecorator(Producto envuelto) {
        this.envuelto = Objects.requireNonNull(envuelto, "producto a decorar");
    }

    /** Costo adicional del extra. */
    protected abstract BigDecimal costoExtra();

    /** Texto del extra que se añade a la descripción. */
    protected abstract String nombreExtra();

    @Override
    public String nombre() {
        return envuelto.nombre();
    }

    @Override
    public BigDecimal precio() {
        return Montos.redondear(envuelto.precio().add(costoExtra()));
    }

    @Override
    public String descripcion() {
        return envuelto.descripcion() + " + " + nombreExtra();
    }

    @Override
    public Categoria categoria() {
        return envuelto.categoria();
    }

    @Override
    public String toString() {
        return descripcion() + " (" + Montos.formato(precio()) + ")";
    }
}
