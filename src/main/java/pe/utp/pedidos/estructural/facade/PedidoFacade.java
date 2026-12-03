package pe.utp.pedidos.estructural.facade;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.UnaryOperator;

import pe.utp.pedidos.controlador.PedidoController;
import pe.utp.pedidos.creacional.ProductoFactory;
import pe.utp.pedidos.estructural.adapter.PasarelaPago;
import pe.utp.pedidos.estructural.adapter.ResultadoPago;
import pe.utp.pedidos.modelo.Categoria;
import pe.utp.pedidos.modelo.Cliente;
import pe.utp.pedidos.modelo.Pedido;
import pe.utp.pedidos.modelo.Producto;

/**
 * "Pedido express" en una sola llamada: crear, armar el producto con extras, pagar y enviar a cocina.
 * <p>
 * // [GoF-Facade] Oculta la coordinación de fábricas, decoradores, controlador y pasarela detrás de
 * un único método. Un cliente simple (p. ej. un botón "Repetir mi último pedido") no necesita
 * conocer los 6 pasos.
 * No reemplaza al controlador: quien necesite control fino sigue usando PedidoController.
 */
public class PedidoFacade {

    private final PedidoController controlador;
    private final Map<Categoria, ProductoFactory> fabricas;

    public PedidoFacade(PedidoController controlador, Map<Categoria, ProductoFactory> fabricas) {
        this.controlador = Objects.requireNonNull(controlador, "controlador");
        this.fabricas = Map.copyOf(fabricas);
    }

    /**
     * @param extras decoradores a aplicar en orden, p. ej. {@code List.of(ConQueso::new, AgrandarCombo::new)}
     * @return el pedido: "En preparación" si el pago se aprobó; "Registrado" si fue rechazado
     */
    public Pedido pedidoExpress(Cliente cliente, String direccion, Categoria categoria, String variante,
            List<UnaryOperator<Producto>> extras, PasarelaPago pasarela) {
        Pedido pedido = controlador.crearPedido(cliente, b -> b.paraDelivery(direccion));

        Producto producto = fabricas.get(categoria).crear(variante);
        for (UnaryOperator<Producto> extra : extras) {
            producto = extra.apply(producto);
        }
        controlador.agregarProducto(pedido.id(), producto, 1);

        ResultadoPago resultado = controlador.pagar(pedido.id(), pasarela);
        if (resultado.aprobado()) {
            controlador.avanzarEstado(pedido.id());
        }
        return pedido;
    }
}
