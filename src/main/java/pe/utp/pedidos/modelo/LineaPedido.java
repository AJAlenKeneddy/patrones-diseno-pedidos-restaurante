package pe.utp.pedidos.modelo;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Una línea del pedido: producto (posiblemente decorado con extras) x cantidad.
 * <p>
 * // [GRASP-Experto] LineaPedido conoce el producto y la cantidad, por eso ella calcula su importe.
 */
public final class LineaPedido {

    private final Producto producto;
    private final int cantidad;

    /** Constructor de paquete: solo Pedido crea líneas ([GRASP-Creador]). */
    LineaPedido(Producto producto, int cantidad) {
        this.producto = Objects.requireNonNull(producto, "producto");
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        this.cantidad = cantidad;
    }

    // [GRASP-Experto]
    public BigDecimal importe() {
        return Montos.redondear(producto.precio().multiply(BigDecimal.valueOf(cantidad)));
    }

    public Producto producto() {
        return producto;
    }

    public int cantidad() {
        return cantidad;
    }

    @Override
    public String toString() {
        return cantidad + " x " + producto.descripcion() + " = " + Montos.formato(importe());
    }
}
