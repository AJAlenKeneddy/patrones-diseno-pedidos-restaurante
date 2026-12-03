package pe.utp.pedidos.comportamiento.strategy;

import java.math.BigDecimal;
import java.util.Objects;

import pe.utp.pedidos.creacional.ConfiguracionRestaurante;
import pe.utp.pedidos.modelo.Montos;

/** // [GoF-Strategy] Porcentaje fijo para estudiantes con carné universitario. */
public class DescuentoEstudiante implements EstrategiaDescuento {

    private final BigDecimal porcentaje;

    /** Usa el porcentaje configurado en el restaurante. */
    public DescuentoEstudiante() {
        this(ConfiguracionRestaurante.INSTANCIA.porcentajeEstudiante());
    }

    public DescuentoEstudiante(BigDecimal porcentaje) {
        this.porcentaje = Objects.requireNonNull(porcentaje, "porcentaje");
    }

    @Override
    public BigDecimal calcular(BigDecimal subtotal) {
        return Montos.porcentaje(subtotal, porcentaje);
    }

    @Override
    public String descripcion() {
        return "Estudiante " + porcentaje.stripTrailingZeros().toPlainString() + "%";
    }
}
