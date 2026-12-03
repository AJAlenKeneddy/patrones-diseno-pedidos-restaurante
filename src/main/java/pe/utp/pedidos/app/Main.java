package pe.utp.pedidos.app;

import java.io.PrintStream;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import pe.utp.pedidos.comportamiento.observer.AppRepartidor;
import pe.utp.pedidos.comportamiento.observer.NotificadorCliente;
import pe.utp.pedidos.comportamiento.observer.PantallaCocina;
import pe.utp.pedidos.controlador.PedidoController;
import pe.utp.pedidos.creacional.BebidaFactory;
import pe.utp.pedidos.creacional.GeneradorIdPedido;
import pe.utp.pedidos.creacional.HamburguesaFactory;
import pe.utp.pedidos.creacional.PizzaFactory;
import pe.utp.pedidos.creacional.ProductoFactory;
import pe.utp.pedidos.estructural.facade.PedidoFacade;
import pe.utp.pedidos.modelo.Categoria;
import pe.utp.pedidos.repositorio.PedidoRepositorioEnMemoria;
import pe.utp.pedidos.servicio.ServicioNotificaciones;
import pe.utp.pedidos.servicio.ServicioPago;

/**
 * Raíz de composición: el ÚNICO lugar donde se eligen las clases concretas y se conectan.
 * <p>
 * // [SOLID-DIP] Todas las demás clases reciben sus dependencias por constructor (interfaces).
 * Cambiar el repositorio en memoria por uno real, o agregar un observador, solo toca este archivo.
 */
public final class Main {

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");
    /** Hora simulada de la demo, dentro del Happy Hour, para que la salida sea repetible. */
    private static final LocalTime HORA_DEMO = LocalTime.of(16, 30);

    private Main() {
    }

    public static void main(String[] args) {
        PrintStream out = System.out;
        Consumer<String> consola = out::println;

        Map<Categoria, ProductoFactory> fabricas = Map.of(
                Categoria.HAMBURGUESA, new HamburguesaFactory(),
                Categoria.PIZZA, new PizzaFactory(),
                Categoria.BEBIDA, new BebidaFactory());

        ServicioNotificaciones notificaciones = new ServicioNotificaciones(List.of(
                new NotificadorCliente(consola),
                new PantallaCocina(consola),
                new AppRepartidor(consola)));

        PedidoController controlador = new PedidoController(
                new PedidoRepositorioEnMemoria(),
                new ServicioPago(),
                notificaciones,
                GeneradorIdPedido.getInstancia());

        PedidoFacade facade = new PedidoFacade(controlador, fabricas);

        Clock relojDemo = Clock.fixed(
                LocalDate.of(2026, 12, 6).atTime(HORA_DEMO).atZone(ZONA_LIMA).toInstant(), ZONA_LIMA);

        new DemoConsola(out, controlador, facade, fabricas, relojDemo).ejecutar();
    }
}
