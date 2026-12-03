package pe.utp.pedidos.modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import pe.utp.pedidos.comportamiento.observer.EventoPedido;
import pe.utp.pedidos.comportamiento.observer.ObservadorPedido;
import pe.utp.pedidos.comportamiento.state.EstadoPedido;
import pe.utp.pedidos.comportamiento.state.Registrado;
import pe.utp.pedidos.comportamiento.state.TransicionInvalidaException;
import pe.utp.pedidos.comportamiento.strategy.EstrategiaDescuento;
import pe.utp.pedidos.comportamiento.strategy.SinDescuento;

/**
 * Pedido de un cliente.
 * <p>
 * // [SOLID-SRP] Pedido solo gestiona sus líneas, sus totales y su ciclo de vida. El cobro
 * (ServicioPago), la persistencia (RepositorioPedidos) y el envío de avisos (observadores)
 * están en otras clases.
 * // [GRASP-Creador] Pedido crea sus LineaPedido porque las contiene y las agrega.
 * // [GRASP-Experto] Pedido calcula su subtotal porque conoce todas sus líneas.
 * // [GoF-State] Contexto: delega las transiciones en su EstadoPedido actual.
 * // [GoF-Observer] Sujeto: notifica a sus ObservadorPedido cada vez que cambia de estado.
 * // [GoF-Strategy] Contexto: delega el cálculo del descuento en su EstrategiaDescuento.
 * // [SOLID-DIP] Solo conoce las interfaces EstadoPedido, ObservadorPedido y EstrategiaDescuento.
 */
public class Pedido {

    private final String id;
    private final Cliente cliente;
    private final DatosEntrega entrega;
    private final List<LineaPedido> lineas = new ArrayList<>();
    private final List<ObservadorPedido> observadores = new ArrayList<>();
    private EstadoPedido estado = new Registrado();
    private EstrategiaDescuento estrategiaDescuento = new SinDescuento();
    private String codigoPago;

    public Pedido(String id, Cliente cliente, DatosEntrega entrega) {
        this.id = Objects.requireNonNull(id, "id");
        this.cliente = Objects.requireNonNull(cliente, "cliente");
        this.entrega = Objects.requireNonNull(entrega, "entrega");
    }

    // ---------------------------------------------------------------- líneas y totales

    // [GRASP-Creador]
    public LineaPedido agregar(Producto producto, int cantidad) {
        exigirQueAdmitaCambios("agregar productos");
        LineaPedido linea = new LineaPedido(producto, cantidad);
        lineas.add(linea);
        return linea;
    }

    // [GRASP-Experto]
    public BigDecimal subtotal() {
        return lineas.stream()
                .map(LineaPedido::importe)
                .reduce(Montos.CERO, BigDecimal::add);
    }

    // [GoF-Strategy] el pedido no sabe QUÉ descuento es, solo lo pide a la estrategia
    public BigDecimal descuento() {
        BigDecimal subtotal = subtotal();
        return Montos.redondear(estrategiaDescuento.calcular(subtotal).min(subtotal));
    }

    public BigDecimal total() {
        return Montos.redondear(subtotal().subtract(descuento()).add(entrega.costoEnvio()));
    }

    // [GoF-Strategy] la estrategia se cambia en tiempo de ejecución
    public void aplicarDescuento(EstrategiaDescuento estrategia) {
        exigirQueAdmitaCambios("aplicar descuentos");
        this.estrategiaDescuento = Objects.requireNonNull(estrategia, "estrategia");
    }

    // ---------------------------------------------------------------- pago

    /** Lo invoca ServicioPago cuando la pasarela aprueba el cobro. */
    public void registrarPago(String codigoOperacion) {
        exigirQueAdmitaCambios("registrar el pago");
        if (estaPagado()) {
            throw new IllegalStateException("El pedido " + id + " ya fue pagado");
        }
        this.codigoPago = Objects.requireNonNull(codigoOperacion, "codigoOperacion");
    }

    public boolean estaPagado() {
        return codigoPago != null;
    }

    // ---------------------------------------------------------------- estado (State)

    // [GoF-State] sin switch: el estado actual decide cuál es el siguiente
    public void avanzar() {
        cambiarA(estado.avanzar(this));
    }

    public void cancelar() {
        cambiarA(estado.cancelar(this));
    }

    private void cambiarA(EstadoPedido nuevo) {
        EstadoPedido anterior = estado;
        estado = nuevo;
        notificar(anterior, nuevo);
    }

    private void exigirQueAdmitaCambios(String accion) {
        if (!estado.admiteCambios()) {
            throw new TransicionInvalidaException(estado.nombre(), accion);
        }
    }

    // ---------------------------------------------------------------- observadores (Observer)

    public void agregarObservador(ObservadorPedido observador) {
        observadores.add(Objects.requireNonNull(observador, "observador"));
    }

    public void quitarObservador(ObservadorPedido observador) {
        observadores.remove(observador);
    }

    // [GoF-Observer]
    private void notificar(EstadoPedido anterior, EstadoPedido nuevo) {
        EventoPedido evento = new EventoPedido(id, cliente, entrega, anterior.nombre(), nuevo.nombre());
        observadores.forEach(o -> o.actualizar(evento));
    }

    // ---------------------------------------------------------------- consultas

    public String id() {
        return id;
    }

    public Cliente cliente() {
        return cliente;
    }

    public DatosEntrega entrega() {
        return entrega;
    }

    public EstadoPedido estado() {
        return estado;
    }

    public EstrategiaDescuento estrategiaDescuento() {
        return estrategiaDescuento;
    }

    public String codigoPago() {
        return codigoPago;
    }

    public List<LineaPedido> lineas() {
        return Collections.unmodifiableList(lineas);
    }
}
