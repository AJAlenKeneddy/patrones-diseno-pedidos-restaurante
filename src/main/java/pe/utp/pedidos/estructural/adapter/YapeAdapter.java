package pe.utp.pedidos.estructural.adapter;

import java.math.BigDecimal;
import java.util.Objects;

import pe.utp.pedidos.estructural.adapter.externo.YapeApiExterna;
import pe.utp.pedidos.estructural.adapter.externo.YapeApiExterna.YapeRechazoException;

/**
 * // [GoF-Adapter] Adapta YapeApiExterna (Adaptee) a PasarelaPago (Target).
 * Traduce soles (BigDecimal) a céntimos (int) y la excepción externa a un ResultadoPago.
 * // [SOLID-OCP] Agregar Plin u otra billetera = otro adaptador; ServicioPago no cambia.
 */
public class YapeAdapter implements PasarelaPago {

    private static final String MEDIO = "Yape";
    private static final int DECIMALES_A_CENTIMOS = 2;

    private final YapeApiExterna api;
    private final String celularPagador;

    public YapeAdapter(YapeApiExterna api, String celularPagador) {
        this.api = Objects.requireNonNull(api, "api");
        this.celularPagador = celularPagador;
    }

    @Override
    public ResultadoPago cobrar(String idPedido, BigDecimal monto) {
        int centimos = monto.movePointRight(DECIMALES_A_CENTIMOS).intValueExact();
        try {
            String operacion = api.solicitarCobro(celularPagador, centimos, "Pedido " + idPedido);
            return ResultadoPago.aprobado(MEDIO, operacion);
        } catch (YapeRechazoException e) {
            return ResultadoPago.rechazado(MEDIO, "Yape rechazó el cobro: " + e.getMessage());
        }
    }

    @Override
    public String nombre() {
        return MEDIO;
    }
}
