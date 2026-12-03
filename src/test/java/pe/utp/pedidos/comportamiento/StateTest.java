package pe.utp.pedidos.comportamiento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import pe.utp.pedidos.comportamiento.state.Cancelado;
import pe.utp.pedidos.comportamiento.state.EnCamino;
import pe.utp.pedidos.comportamiento.state.EnPreparacion;
import pe.utp.pedidos.comportamiento.state.Entregado;
import pe.utp.pedidos.comportamiento.state.EstadoPedido;
import pe.utp.pedidos.comportamiento.state.Registrado;
import pe.utp.pedidos.comportamiento.state.TransicionInvalidaException;
import pe.utp.pedidos.comportamiento.strategy.DescuentoEstudiante;
import pe.utp.pedidos.modelo.Bebida;
import pe.utp.pedidos.modelo.Cliente;
import pe.utp.pedidos.modelo.DatosEntrega;
import pe.utp.pedidos.modelo.Montos;
import pe.utp.pedidos.modelo.Pedido;

/** State: flujo válido y transiciones inválidas. */
class StateTest {

    private static Pedido pedido(boolean delivery) {
        DatosEntrega entrega = delivery
                ? new DatosEntrega("Av. Arequipa 100", null, null, Montos.soles("5.00"))
                : new DatosEntrega("Recojo en tienda", null, null, Montos.CERO);
        Pedido pedido = new Pedido("PED-E", new Cliente("Ana", "999111222"), entrega);
        pedido.agregar(new Bebida("Gaseosa", Montos.soles("4.00")), 1);
        return pedido;
    }

    private static Pedido pagado(boolean delivery) {
        Pedido pedido = pedido(delivery);
        pedido.registrarPago("OP-1");
        return pedido;
    }

    @Test
    void flujoCompletoDeDelivery() {
        Pedido pedido = pagado(true);
        assertEquals(Registrado.NOMBRE, pedido.estado().nombre());
        pedido.avanzar();
        assertEquals(EnPreparacion.NOMBRE, pedido.estado().nombre());
        pedido.avanzar();
        assertEquals(EnCamino.NOMBRE, pedido.estado().nombre());
        pedido.avanzar();
        assertEquals(Entregado.NOMBRE, pedido.estado().nombre());
        assertTrue(pedido.estado().esFinal());
    }

    @Test
    void recojoEnTiendaSaltaEnCamino() {
        Pedido pedido = pagado(false);
        pedido.avanzar();
        pedido.avanzar();
        assertEquals(Entregado.NOMBRE, pedido.estado().nombre());
    }

    @Test
    void noSePuedeAvanzarSinPagar() {
        Pedido pedido = pedido(true);
        assertThrows(TransicionInvalidaException.class, pedido::avanzar);
        assertEquals(Registrado.NOMBRE, pedido.estado().nombre());
    }

    @Test
    void noSePuedeCancelarUnPedidoEnCamino() {
        Pedido pedido = pagado(true);
        pedido.avanzar();
        pedido.avanzar();
        TransicionInvalidaException ex = assertThrows(TransicionInvalidaException.class, pedido::cancelar);
        assertTrue(ex.getMessage().contains(EnCamino.NOMBRE));
    }

    @Test
    void estadosFinalesNoAdmitenTransiciones() {
        Pedido cancelado = pedido(true);
        cancelado.cancelar();
        assertEquals(Cancelado.NOMBRE, cancelado.estado().nombre());
        assertThrows(TransicionInvalidaException.class, cancelado::avanzar);
        assertThrows(TransicionInvalidaException.class, cancelado::cancelar);
    }

    @Test
    void soloRegistradoAdmiteCambios() {
        Pedido pedido = pagado(true);
        pedido.avanzar();
        assertThrows(TransicionInvalidaException.class,
                () -> pedido.agregar(new Bebida("Agua", Montos.soles("2.50")), 1));
        assertThrows(TransicionInvalidaException.class,
                () -> pedido.aplicarDescuento(new DescuentoEstudiante()));
    }

    @Test
    void todosLosEstadosRespetanElContrato() {
        // LSP: cualquier EstadoPedido devuelve un estado o lanza TransicionInvalidaException
        List<EstadoPedido> estados = List.of(new Registrado(), new EnPreparacion(), new EnCamino(),
                new Entregado(), new Cancelado());
        Pedido contexto = pagado(true);
        for (EstadoPedido estado : estados) {
            assertFalse(estado.nombre().isBlank());
            try {
                assertTrue(estado.avanzar(contexto) instanceof EstadoPedido);
            } catch (TransicionInvalidaException esperada) {
                assertTrue(estado.esFinal());
            }
        }
    }
}
