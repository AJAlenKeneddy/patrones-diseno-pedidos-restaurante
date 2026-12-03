package pe.utp.pedidos.comportamiento.strategy;

import java.math.BigDecimal;

import pe.utp.pedidos.modelo.Montos;

/** // [GoF-Strategy] Estrategia por defecto (Null Object): evita preguntar "if descuento != null". */
public class SinDescuento implements EstrategiaDescuento {

    @Override
    public BigDecimal calcular(BigDecimal subtotal) {
        return Montos.CERO;
    }

    @Override
    public String descripcion() {
        return "Sin descuento";
    }
}
