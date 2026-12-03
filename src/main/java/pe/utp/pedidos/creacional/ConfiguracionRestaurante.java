package pe.utp.pedidos.creacional;

import static pe.utp.pedidos.modelo.Montos.soles;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * Parámetros de negocio del restaurante, en un único lugar.
 * <p>
 * // [GoF-Singleton] Variante "enum singleton" (Bloch, Effective Java): la JVM garantiza una sola
 * instancia, thread-safe y a prueba de serialización/reflexión.
 * // [Antipatrón evitado: Magic Numbers] el costo de delivery, porcentajes y horarios no aparecen
 * como literales sueltos en las estrategias ni en el builder.
 */
public enum ConfiguracionRestaurante {
    INSTANCIA;

    private final String nombre = "La Sazón Delivery";
    private final BigDecimal costoDelivery = soles("5.00");
    private final BigDecimal porcentajeEstudiante = new BigDecimal("10");
    private final BigDecimal porcentajeHappyHour = new BigDecimal("20");
    private final LocalTime inicioHappyHour = LocalTime.of(15, 0);
    private final LocalTime finHappyHour = LocalTime.of(18, 0);

    public String nombre() {
        return nombre;
    }

    public BigDecimal costoDelivery() {
        return costoDelivery;
    }

    public BigDecimal porcentajeEstudiante() {
        return porcentajeEstudiante;
    }

    public BigDecimal porcentajeHappyHour() {
        return porcentajeHappyHour;
    }

    public LocalTime inicioHappyHour() {
        return inicioHappyHour;
    }

    public LocalTime finHappyHour() {
        return finHappyHour;
    }
}
