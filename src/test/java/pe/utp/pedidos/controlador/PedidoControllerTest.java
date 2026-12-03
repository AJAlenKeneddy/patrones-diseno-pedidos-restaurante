package pe.utp.pedidos.controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import pe.utp.pedidos.comportamiento.observer.EventoPedido;
import pe.utp.pedidos.comportamiento.state.EnPreparacion;
import pe.utp.pedidos.comportamiento.state.Registrado;
import pe.utp.pedidos.creacional.HamburguesaFactory;
import pe.utp.pedidos.estructural.adapter.PasarelaPago;
import pe.utp.pedidos.estructural.adapter.ResultadoPago;
import pe.utp.pedidos.estructural.decorator.ConQueso;
import pe.utp.pedidos.estructural.facade.PedidoFacade;
import pe.utp.pedidos.modelo.Categoria;
import pe.utp.pedidos.modelo.Cliente;
import pe.utp.pedidos.modelo.Montos;
import pe.utp.pedidos.modelo.Pedido;
import pe.utp.pedidos.repositorio.PedidoRepositorioEnMemoria;
import pe.utp.pedidos.servicio.ServicioNotificaciones;
import pe.utp.pedidos.servicio.ServicioPago;

/** GRASP Controlador + DIP: todas las dependencias son reemplazables por dobles de prueba. */
class PedidoControllerTest {

    private final List<EventoPedido> eventos = new ArrayList<>();
    private final AtomicInteger secuencia = new AtomicInteger();
    private PedidoController controlador;

    /** Pasarela falsa: aprueba o rechaza según se configure. */
    private static PasarelaPago pasarelaQue(boolean aprueba) {
        return new PasarelaPago() {
            @Override
            public ResultadoPago cobrar(String idPedido, BigDecimal monto) {
                return aprueba ? ResultadoPago.aprobado("Fake", "F-1") : ResultadoPago.rechazado("Fake", "No");
            }

            @Override
            public String nombre() {
                return "Fake";
            }
        };
    }

    @BeforeEach
    void armar() {
        controlador = new PedidoController(new PedidoRepositorioEnMemoria(), new ServicioPago(),
                new ServicioNotificaciones(List.of(eventos::add)),
                () -> "T-" + secuencia.incrementAndGet()); // generador de ids inyectado
    }

    @Test
    void flujoCrearPagarAvanzarNotificaAObservadoresSuscritos() {
        Pedido pedido = controlador.crearPedido(new Cliente("Ana", "987654321"), b -> b.paraDelivery("Av. 1"));
        controlador.agregarProducto(pedido.id(), new HamburguesaFactory().crear("clasica"), 1);

        assertTrue(controlador.pagar(pedido.id(), pasarelaQue(true)).aprobado());
        controlador.avanzarEstado(pedido.id());

        assertEquals("T-1", pedido.id());
        assertEquals(EnPreparacion.NOMBRE, pedido.estado().nombre());
        assertEquals(1, eventos.size());
    }

    @Test
    void pagoRechazadoNoMarcaElPedidoComoPagado() {
        Pedido pedido = controlador.crearPedido(new Cliente("Ana", "987654321"), b -> b);
        controlador.agregarProducto(pedido.id(), new HamburguesaFactory().crear("clasica"), 1);

        assertFalse(controlador.pagar(pedido.id(), pasarelaQue(false)).aprobado());
        assertFalse(pedido.estaPagado());
    }

    @Test
    void pedidoInexistenteLanzaExcepcion() {
        assertThrows(PedidoNoEncontradoException.class, () -> controlador.avanzarEstado("NO-EXISTE"));
    }

    @Test
    void facadeHaceTodoElFlujoEnUnaLlamada() {
        PedidoFacade facade = new PedidoFacade(controlador, Map.of(Categoria.HAMBURGUESA, new HamburguesaFactory()));

        Pedido ok = facade.pedidoExpress(new Cliente("Luis", "912345678"), "Jr. Ica 450",
                Categoria.HAMBURGUESA, "clasica", List.of(ConQueso::new), pasarelaQue(true));
        Pedido rechazado = facade.pedidoExpress(new Cliente("Luis", "912345678"), "Jr. Ica 450",
                Categoria.HAMBURGUESA, "clasica", List.of(), pasarelaQue(false));

        assertEquals(EnPreparacion.NOMBRE, ok.estado().nombre());
        assertEquals(Montos.soles("18.40"), ok.subtotal());
        assertEquals(Registrado.NOMBRE, rechazado.estado().nombre());
        assertEquals(2, controlador.listar().size());
    }
}
