package pe.utp.pedidos.comportamiento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import pe.utp.pedidos.comportamiento.observer.AppRepartidor;
import pe.utp.pedidos.comportamiento.observer.EventoPedido;
import pe.utp.pedidos.comportamiento.observer.NotificadorCliente;
import pe.utp.pedidos.comportamiento.observer.ObservadorPedido;
import pe.utp.pedidos.comportamiento.observer.PantallaCocina;
import pe.utp.pedidos.comportamiento.state.EnCamino;
import pe.utp.pedidos.comportamiento.state.EnPreparacion;
import pe.utp.pedidos.comportamiento.state.Registrado;
import pe.utp.pedidos.modelo.Bebida;
import pe.utp.pedidos.modelo.Cliente;
import pe.utp.pedidos.modelo.DatosEntrega;
import pe.utp.pedidos.modelo.Montos;
import pe.utp.pedidos.modelo.Pedido;

/** Observer: cliente, cocina y repartidor se enteran de los cambios de estado. */
class ObserverTest {

    private static Pedido pedidoPagado() {
        Pedido pedido = new Pedido("PED-O", new Cliente("Ana", "999111222"),
                new DatosEntrega("Av. Brasil 200", "Puerta azul", "Sin ají", Montos.soles("5.00")));
        pedido.agregar(new Bebida("Gaseosa", Montos.soles("4.00")), 1);
        pedido.registrarPago("OP-1");
        return pedido;
    }

    @Test
    void todosLosObservadoresRecibenElEvento() {
        Pedido pedido = pedidoPagado();
        List<EventoPedido> espia1 = new ArrayList<>();
        List<EventoPedido> espia2 = new ArrayList<>();
        pedido.agregarObservador(espia1::add);
        pedido.agregarObservador(espia2::add);

        pedido.avanzar();

        assertEquals(1, espia1.size());
        assertEquals(1, espia2.size());
        assertEquals(Registrado.NOMBRE, espia1.get(0).estadoAnterior());
        assertEquals(EnPreparacion.NOMBRE, espia1.get(0).estadoNuevo());
    }

    @Test
    void observadorRetiradoYaNoRecibeEventos() {
        Pedido pedido = pedidoPagado();
        List<EventoPedido> recibidos = new ArrayList<>();
        ObservadorPedido espia = recibidos::add;
        pedido.agregarObservador(espia);
        pedido.avanzar();

        pedido.quitarObservador(espia);
        pedido.avanzar();

        assertEquals(1, recibidos.size());
    }

    @Test
    void cadaObservadorConcretoReaccionaSoloALoQueLeInteresa() {
        Pedido pedido = pedidoPagado();
        List<String> cliente = new ArrayList<>();
        List<String> cocina = new ArrayList<>();
        List<String> repartidor = new ArrayList<>();
        pedido.agregarObservador(new NotificadorCliente(cliente::add));
        pedido.agregarObservador(new PantallaCocina(cocina::add));
        pedido.agregarObservador(new AppRepartidor(repartidor::add));

        pedido.avanzar(); // -> En preparación
        pedido.avanzar(); // -> En camino
        pedido.avanzar(); // -> Entregado

        assertEquals(3, cliente.size());
        assertEquals(1, cocina.size());
        assertTrue(cocina.get(0).contains("Sin ají"));
        assertEquals(2, repartidor.size());
        assertTrue(repartidor.get(0).contains("Av. Brasil 200"));
        assertTrue(cliente.get(1).contains(EnCamino.NOMBRE));
    }
}
