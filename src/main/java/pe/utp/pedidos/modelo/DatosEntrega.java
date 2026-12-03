package pe.utp.pedidos.modelo;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Datos opcionales de entrega del pedido (objeto de valor inmutable).
 * Lo arma PedidoBuilder, que es quien conoce los valores por defecto.
 *
 * @param direccion  dirección de entrega; "Recojo en tienda" si no es delivery
 * @param referencia referencia opcional para el repartidor
 * @param notas      indicaciones para cocina (p. ej. "sin cebolla")
 * @param costoEnvio costo de delivery ya resuelto (0 si recoge en tienda)
 */
public record DatosEntrega(String direccion, String referencia, String notas, BigDecimal costoEnvio) {

    public DatosEntrega {
        Objects.requireNonNull(direccion, "direccion");
        referencia = referencia == null ? "" : referencia;
        notas = notas == null ? "" : notas;
        costoEnvio = Montos.validarNoNegativo(costoEnvio);
    }

    public boolean esDelivery() {
        return costoEnvio.signum() > 0;
    }
}
