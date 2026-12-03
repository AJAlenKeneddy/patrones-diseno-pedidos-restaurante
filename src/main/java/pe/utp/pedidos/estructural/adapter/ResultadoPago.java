package pe.utp.pedidos.estructural.adapter;

/** Resultado uniforme de un cobro, sin importar la pasarela que lo hizo. */
public record ResultadoPago(boolean aprobado, String medio, String codigoOperacion, String mensaje) {

    public static ResultadoPago aprobado(String medio, String codigoOperacion) {
        return new ResultadoPago(true, medio, codigoOperacion, "Pago aprobado");
    }

    public static ResultadoPago rechazado(String medio, String motivo) {
        return new ResultadoPago(false, medio, null, motivo);
    }
}
