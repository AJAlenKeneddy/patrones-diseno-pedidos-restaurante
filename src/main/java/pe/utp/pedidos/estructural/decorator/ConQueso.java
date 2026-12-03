package pe.utp.pedidos.estructural.decorator;

import java.math.BigDecimal;

import pe.utp.pedidos.modelo.Montos;
import pe.utp.pedidos.modelo.Producto;

/** // [GoF-Decorator] Decorador concreto: agrega queso cheddar. */
public class ConQueso extends ExtraDecorator {

    static final BigDecimal COSTO = Montos.soles("2.50");

    public ConQueso(Producto producto) {
        super(producto);
    }

    @Override
    protected BigDecimal costoExtra() {
        return COSTO;
    }

    @Override
    protected String nombreExtra() {
        return "queso cheddar";
    }
}
