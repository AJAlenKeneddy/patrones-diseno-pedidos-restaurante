package pe.utp.pedidos.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Utilidades de dinero (soles). Centraliza escala, redondeo y formato.
 * <p>
 * // [Antipatrón evitado: Magic Numbers] la escala (2), el redondeo y el símbolo "S/" están en
 * constantes con nombre, no repetidos como literales en cada clase.
 */
public final class Montos {

    public static final int ESCALA = 2;
    public static final RoundingMode REDONDEO = RoundingMode.HALF_UP;
    public static final String SIMBOLO = "S/";
    public static final BigDecimal CERO = soles("0.00");
    private static final BigDecimal CIEN = new BigDecimal("100");

    private Montos() {
    }

    /** Crea un monto en soles a partir de un texto, p. ej. {@code soles("15.90")}. */
    public static BigDecimal soles(String valor) {
        return new BigDecimal(valor).setScale(ESCALA, REDONDEO);
    }

    public static BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(ESCALA, REDONDEO);
    }

    /** Calcula {@code porcentaje}% de {@code monto}, redondeado a céntimos. */
    public static BigDecimal porcentaje(BigDecimal monto, BigDecimal porcentaje) {
        return redondear(monto.multiply(porcentaje).divide(CIEN, ESCALA, REDONDEO));
    }

    public static BigDecimal validarNoNegativo(BigDecimal valor) {
        Objects.requireNonNull(valor, "monto");
        if (valor.signum() < 0) {
            throw new IllegalArgumentException("El monto no puede ser negativo: " + valor);
        }
        return redondear(valor);
    }

    public static String formato(BigDecimal valor) {
        return SIMBOLO + " " + redondear(valor).toPlainString();
    }
}
