package pe.utp.pedidos.comportamiento.strategy;

import java.math.BigDecimal;
import java.util.Objects;

import pe.utp.pedidos.modelo.Montos;

/** // [GoF-Strategy] Monto fijo de descuento si la compra supera un mínimo. */
public class DescuentoCupon implements EstrategiaDescuento {

    private final String codigo;
    private final BigDecimal montoFijo;
    private final BigDecimal compraMinima;

    public DescuentoCupon(String codigo, BigDecimal montoFijo, BigDecimal compraMinima) {
        this.codigo = Objects.requireNonNull(codigo, "codigo");
        this.montoFijo = Montos.validarNoNegativo(montoFijo);
        this.compraMinima = Montos.validarNoNegativo(compraMinima);
    }

    @Override
    public BigDecimal calcular(BigDecimal subtotal) {
        if (subtotal.compareTo(compraMinima) < 0) {
            return Montos.CERO;
        }
        return montoFijo.min(subtotal);
    }

    @Override
    public String descripcion() {
        return "Cupón " + codigo + " (-" + Montos.formato(montoFijo)
                + " desde " + Montos.formato(compraMinima) + ")";
    }
}
