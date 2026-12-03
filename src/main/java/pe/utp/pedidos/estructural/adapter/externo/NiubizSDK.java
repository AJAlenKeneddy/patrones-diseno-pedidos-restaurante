package pe.utp.pedidos.estructural.adapter.externo;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * SIMULACIÓN del SDK de tarjetas de Niubiz (no lo podemos modificar).
 * Su firma es incompatible con PasarelaPago: método en inglés, monto como double, código de
 * moneda y respuesta en un Map con códigos ("000" = aprobado).
 */
public class NiubizSDK {

    public static final String ACTION_CODE = "ACTION_CODE";
    public static final String AUTH_CODE = "AUTHORIZATION_CODE";
    public static final String CODIGO_APROBADO = "000";
    public static final String CODIGO_SIN_FONDOS = "116";
    /** Token de prueba que simula una tarjeta sin fondos. */
    public static final String TOKEN_SIN_FONDOS = "tok_sin_fondos";

    private final AtomicInteger secuencia = new AtomicInteger(500000);

    public Map<String, String> authorize(String cardToken, double amount, String currencyCode) {
        if (TOKEN_SIN_FONDOS.equals(cardToken)) {
            return Map.of(ACTION_CODE, CODIGO_SIN_FONDOS);
        }
        return Map.of(ACTION_CODE, CODIGO_APROBADO,
                AUTH_CODE, String.valueOf(secuencia.incrementAndGet()));
    }
}
