package pe.utp.pedidos.estructural.adapter;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

import pe.utp.pedidos.estructural.adapter.externo.NiubizSDK;

/**
 * // [GoF-Adapter] Adapta NiubizSDK (Adaptee) a PasarelaPago (Target).
 * Traduce BigDecimal a double + moneda ISO y el Map de códigos a un ResultadoPago.
 */
public class TarjetaAdapter implements PasarelaPago {

    private static final String MEDIO = "Tarjeta (Niubiz)";
    private static final String MONEDA_PEN = "PEN";

    private final NiubizSDK sdk;
    private final String tokenTarjeta;

    public TarjetaAdapter(NiubizSDK sdk, String tokenTarjeta) {
        this.sdk = Objects.requireNonNull(sdk, "sdk");
        this.tokenTarjeta = Objects.requireNonNull(tokenTarjeta, "tokenTarjeta");
    }

    @Override
    public ResultadoPago cobrar(String idPedido, BigDecimal monto) {
        Map<String, String> respuesta = sdk.authorize(tokenTarjeta, monto.doubleValue(), MONEDA_PEN);
        String codigo = respuesta.get(NiubizSDK.ACTION_CODE);
        if (NiubizSDK.CODIGO_APROBADO.equals(codigo)) {
            return ResultadoPago.aprobado(MEDIO, "NB-" + respuesta.get(NiubizSDK.AUTH_CODE));
        }
        return ResultadoPago.rechazado(MEDIO, "Tarjeta denegada (código " + codigo + ")");
    }

    @Override
    public String nombre() {
        return MEDIO;
    }
}
