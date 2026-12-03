package pe.utp.pedidos.estructural.adapter.externo;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * SIMULACIÓN de una librería externa de Yape (no la podemos modificar).
 * Su firma es incompatible con PasarelaPago: trabaja en céntimos (int), pide el celular del
 * pagador, devuelve un String y avisa los rechazos con una excepción verificada.
 */
public class YapeApiExterna {

    /** Límite por operación de la billetera: S/ 500.00 expresado en céntimos. */
    public static final int LIMITE_CENTIMOS = 50_000;
    private static final String PATRON_CELULAR = "9\\d{8}";

    private final AtomicInteger secuencia = new AtomicInteger(1000);

    public String solicitarCobro(String celularYape, int montoCentimos, String glosa)
            throws YapeRechazoException {
        if (celularYape == null || !celularYape.matches(PATRON_CELULAR)) {
            throw new YapeRechazoException("CELULAR_INVALIDO");
        }
        if (montoCentimos <= 0 || montoCentimos > LIMITE_CENTIMOS) {
            throw new YapeRechazoException("MONTO_FUERA_DE_LIMITE");
        }
        return "YP-" + secuencia.incrementAndGet();
    }

    /** Excepción propia de la librería externa. */
    public static class YapeRechazoException extends Exception {
        public YapeRechazoException(String codigo) {
            super(codigo);
        }
    }
}
