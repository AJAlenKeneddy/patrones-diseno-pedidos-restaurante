package pe.utp.pedidos.controlador;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import pe.utp.pedidos.comportamiento.state.EstadoPedido;
import pe.utp.pedidos.comportamiento.strategy.EstrategiaDescuento;
import pe.utp.pedidos.creacional.PedidoBuilder;
import pe.utp.pedidos.estructural.adapter.PasarelaPago;
import pe.utp.pedidos.estructural.adapter.ResultadoPago;
import pe.utp.pedidos.modelo.Cliente;
import pe.utp.pedidos.modelo.Pedido;
import pe.utp.pedidos.modelo.Producto;
import pe.utp.pedidos.repositorio.RepositorioPedidos;
import pe.utp.pedidos.servicio.ServicioNotificaciones;
import pe.utp.pedidos.servicio.ServicioPago;

/**
 * Punto de entrada de los eventos del sistema: crearPedido, agregarProducto, aplicarDescuento,
 * pagar, avanzarEstado y cancelar.
 * <p>
 * // [GRASP-Controlador] Recibe cada evento y lo DELEGA; no tiene reglas de negocio propias
 * (las reglas están en Pedido, los estados, las estrategias y los servicios).
 * // [GRASP-BajoAcoplamiento] Solo conoce interfaces y servicios inyectados por constructor.
 * // [SOLID-DIP] Inyección por constructor: Main decide qué implementaciones usar.
 * // [Antipatrón evitado: God Class] el controlador no calcula, no cobra, no notifica ni guarda:
 * coordina a quienes sí lo hacen.
 */
public class PedidoController {

    private final RepositorioPedidos repositorio;
    private final ServicioPago servicioPago;
    private final ServicioNotificaciones servicioNotificaciones;
    private final Supplier<String> generadorIds;

    public PedidoController(RepositorioPedidos repositorio, ServicioPago servicioPago,
            ServicioNotificaciones servicioNotificaciones, Supplier<String> generadorIds) {
        this.repositorio = Objects.requireNonNull(repositorio, "repositorio");
        this.servicioPago = Objects.requireNonNull(servicioPago, "servicioPago");
        this.servicioNotificaciones = Objects.requireNonNull(servicioNotificaciones, "servicioNotificaciones");
        this.generadorIds = Objects.requireNonNull(generadorIds, "generadorIds");
    }

    /**
     * Evento "crear pedido". Los datos opcionales se indican sobre el Builder, p. ej.
     * {@code crearPedido(cliente, b -> b.paraDelivery("Av. Lima 123").conNotas("sin ají"))}.
     */
    public Pedido crearPedido(Cliente cliente, UnaryOperator<PedidoBuilder> opciones) {
        Pedido pedido = opciones.apply(PedidoBuilder.nuevo(generadorIds.get(), cliente)).build();
        servicioNotificaciones.suscribir(pedido);
        repositorio.guardar(pedido);
        return pedido;
    }

    public Pedido agregarProducto(String idPedido, Producto producto, int cantidad) {
        Pedido pedido = buscar(idPedido);
        pedido.agregar(producto, cantidad);
        repositorio.guardar(pedido);
        return pedido;
    }

    public Pedido aplicarDescuento(String idPedido, EstrategiaDescuento estrategia) {
        Pedido pedido = buscar(idPedido);
        pedido.aplicarDescuento(estrategia);
        repositorio.guardar(pedido);
        return pedido;
    }

    public ResultadoPago pagar(String idPedido, PasarelaPago pasarela) {
        Pedido pedido = buscar(idPedido);
        ResultadoPago resultado = servicioPago.pagar(pedido, pasarela);
        repositorio.guardar(pedido);
        return resultado;
    }

    public EstadoPedido avanzarEstado(String idPedido) {
        Pedido pedido = buscar(idPedido);
        pedido.avanzar();
        repositorio.guardar(pedido);
        return pedido.estado();
    }

    public EstadoPedido cancelar(String idPedido) {
        Pedido pedido = buscar(idPedido);
        pedido.cancelar();
        repositorio.guardar(pedido);
        return pedido.estado();
    }

    public Pedido buscar(String idPedido) {
        return repositorio.buscarPorId(idPedido)
                .orElseThrow(() -> new PedidoNoEncontradoException(idPedido));
    }

    public List<Pedido> listar() {
        return repositorio.listar();
    }
}
