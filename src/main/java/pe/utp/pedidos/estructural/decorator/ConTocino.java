package pe.utp.pedidos.estructural.decorator;

import java.math.BigDecimal;

import pe.utp.pedidos.modelo.Montos;
import pe.utp.pedidos.modelo.Producto;

/** // [GoF-Decorator] Decorador concreto: agrega tocino ahumado. */
public class ConTocino extends ExtraDecorator {

    static final BigDecimal COSTO = Montos.soles("3.50");

    public ConTocino(Producto producto) {
        super(producto);
    }

    @Override
    protected BigDecimal costoExtra() {
        return COSTO;
    }

    @Override
    protected String nombreExtra() {
        return "tocino ahumado";
    }
}
