package pe.utp.pedidos.estructural.decorator;

import java.math.BigDecimal;

import pe.utp.pedidos.modelo.Montos;
import pe.utp.pedidos.modelo.Producto;

/** // [GoF-Decorator] Decorador concreto: convierte el producto en combo (papas + gaseosa). */
public class AgrandarCombo extends ExtraDecorator {

    static final BigDecimal COSTO = Montos.soles("7.90");

    public AgrandarCombo(Producto producto) {
        super(producto);
    }

    @Override
    protected BigDecimal costoExtra() {
        return COSTO;
    }

    @Override
    protected String nombreExtra() {
        return "combo (papas + gaseosa)";
    }
}
