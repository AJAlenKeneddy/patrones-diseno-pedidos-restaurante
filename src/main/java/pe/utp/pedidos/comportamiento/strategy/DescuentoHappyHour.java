package pe.utp.pedidos.comportamiento.strategy;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalTime;
import java.util.Objects;

import pe.utp.pedidos.creacional.ConfiguracionRestaurante;
import pe.utp.pedidos.modelo.Montos;

/**
 * // [GoF-Strategy] Porcentaje de descuento solo dentro de la franja horaria de Happy Hour.
 * // [SOLID-DIP] Recibe un Clock por constructor: en pruebas se fija la hora sin esperar al reloj real.
 */
public class DescuentoHappyHour implements EstrategiaDescuento {

    private final Clock reloj;
    private final LocalTime inicio;
    private final LocalTime fin;
    private final BigDecimal porcentaje;

    /** Usa la franja y el porcentaje configurados en el restaurante. */
    public DescuentoHappyHour(Clock reloj) {
        this(reloj,
                ConfiguracionRestaurante.INSTANCIA.inicioHappyHour(),
                ConfiguracionRestaurante.INSTANCIA.finHappyHour(),
                ConfiguracionRestaurante.INSTANCIA.porcentajeHappyHour());
    }

    public DescuentoHappyHour(Clock reloj, LocalTime inicio, LocalTime fin, BigDecimal porcentaje) {
        this.reloj = Objects.requireNonNull(reloj, "reloj");
        this.inicio = Objects.requireNonNull(inicio, "inicio");
        this.fin = Objects.requireNonNull(fin, "fin");
        this.porcentaje = Objects.requireNonNull(porcentaje, "porcentaje");
    }

    @Override
    public BigDecimal calcular(BigDecimal subtotal) {
        LocalTime ahora = LocalTime.now(reloj);
        boolean enFranja = !ahora.isBefore(inicio) && ahora.isBefore(fin);
        return enFranja ? Montos.porcentaje(subtotal, porcentaje) : Montos.CERO;
    }

    @Override
    public String descripcion() {
        return "Happy Hour " + porcentaje.stripTrailingZeros().toPlainString() + "% (" + inicio + "-" + fin + ")";
    }
}
