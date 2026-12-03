package pe.utp.pedidos.servicio;

import pe.utp.pedidos.comportamiento.state.TransicionInvalidaException;
import pe.utp.pedidos.estructural.adapter.PasarelaPago;
import pe.utp.pedidos.estructural.adapter.ResultadoPago;
import pe.utp.pedidos.modelo.Pedido;

/**
 * Cobra un pedido usando cualquier pasarela.
 * <p>
 * // [GRASP-FabricacionPura] El cobro no es responsabilidad natural de Pedido ni de la pasarela;
 * esta clase de servicio la concentra.
 * // [SOLID-SRP] Pedido no sabe cobrar; ServicioPago no sabe calcular totales (se los pide a Pedido).
 * // [SOLID-DIP] Recibe la abstracción PasarelaPago; no conoce Yape ni Niubiz.
 */
public class ServicioPago {

    public ResultadoPago pagar(Pedido pedido, PasarelaPago pasarela) {
        if (!pedido.estado().admiteCambios()) {
            throw new TransicionInvalidaException(pedido.estado().nombre(), "pagar");
        }
        if (pedido.estaPagado()) {
            throw new IllegalStateException("El pedido " + pedido.id() + " ya fue pagado");
        }
        ResultadoPago resultado = pasarela.cobrar(pedido.id(), pedido.total());
        if (resultado.aprobado()) {
            pedido.registrarPago(resultado.codigoOperacion());
        }
        return resultado;
    }
}
