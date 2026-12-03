package pe.utp.pedidos.app;

import java.io.PrintStream;
import java.time.Clock;
import java.util.List;
import java.util.Map;

import pe.utp.pedidos.comportamiento.state.TransicionInvalidaException;
import pe.utp.pedidos.comportamiento.strategy.DescuentoCupon;
import pe.utp.pedidos.comportamiento.strategy.DescuentoEstudiante;
import pe.utp.pedidos.comportamiento.strategy.DescuentoHappyHour;
import pe.utp.pedidos.comportamiento.strategy.EstrategiaDescuento;
import pe.utp.pedidos.comportamiento.strategy.SinDescuento;
import pe.utp.pedidos.controlador.PedidoController;
import pe.utp.pedidos.creacional.ConfiguracionRestaurante;
import pe.utp.pedidos.creacional.GeneradorIdPedido;
import pe.utp.pedidos.creacional.ProductoFactory;
import pe.utp.pedidos.creacional.ProductoNoDisponibleException;
import pe.utp.pedidos.estructural.adapter.PasarelaPago;
import pe.utp.pedidos.estructural.adapter.ResultadoPago;
import pe.utp.pedidos.estructural.adapter.TarjetaAdapter;
import pe.utp.pedidos.estructural.adapter.YapeAdapter;
import pe.utp.pedidos.estructural.adapter.externo.NiubizSDK;
import pe.utp.pedidos.estructural.adapter.externo.YapeApiExterna;
import pe.utp.pedidos.estructural.decorator.AgrandarCombo;
import pe.utp.pedidos.estructural.decorator.ConQueso;
import pe.utp.pedidos.estructural.decorator.ConTocino;
import pe.utp.pedidos.estructural.facade.PedidoFacade;
import pe.utp.pedidos.modelo.Categoria;
import pe.utp.pedidos.modelo.Cliente;
import pe.utp.pedidos.modelo.LineaPedido;
import pe.utp.pedidos.modelo.Montos;
import pe.utp.pedidos.modelo.Pedido;
import pe.utp.pedidos.modelo.Producto;

/**
 * Demo narrada para la exposición: recorre cada problema y muestra qué patrón lo resuelve.
 * Solo usa la API pública (controlador, facade, fábricas); no contiene reglas de negocio.
 */
class DemoConsola {

    private static final String LINEA = "=".repeat(78);
    private static final String CELULAR_ANA = "987654321";

    private final PrintStream out;
    private final PedidoController controlador;
    private final PedidoFacade facade;
    private final Map<Categoria, ProductoFactory> fabricas;
    private final Clock reloj;

    DemoConsola(PrintStream out, PedidoController controlador, PedidoFacade facade,
            Map<Categoria, ProductoFactory> fabricas, Clock reloj) {
        this.out = out;
        this.controlador = controlador;
        this.facade = facade;
        this.fabricas = fabricas;
        this.reloj = reloj;
    }

    void ejecutar() {
        out.println(LINEA);
        out.println("  " + ConfiguracionRestaurante.INSTANCIA.nombre().toUpperCase()
                + " - Sistema de Pedidos con Delivery");
        out.println("  Demo de patrones GoF + SOLID + GRASP (Patrones de Diseño - UTP)");
        out.println(LINEA);

        Cliente ana = new Cliente("Ana Torres", CELULAR_ANA);
        Producto burger = paso1CrearProductos();
        Producto burgerConExtras = paso2Extras(burger);
        Pedido pedido = paso3CrearPedido(ana, burgerConExtras);
        paso4Descuentos(pedido);
        paso5Pagos(pedido);
        paso6EstadosYNotificaciones(pedido);
        paso7TransicionesInvalidas(ana);
        paso8Facade();
        cierre();
    }

    // ------------------------------------------------------------------ 1. Factory Method + Singleton
    private Producto paso1CrearProductos() {
        titulo(1, "Crear distintos productos sin if/else ni 'new' dispersos",
                "Factory Method (ProductoFactory) + Singleton (GeneradorIdPedido, ConfiguracionRestaurante)");

        Producto burger = fabricas.get(Categoria.HAMBURGUESA).crear("clasica");
        Producto pizza = fabricas.get(Categoria.PIZZA).crear("hawaiana");
        Producto bebida = fabricas.get(Categoria.BEBIDA).crear("chicha");
        out.println(" El cliente pide por categoría + variante; cada fábrica decide la clase concreta:");
        out.println("   HamburguesaFactory -> " + burger + "  [" + burger.getClass().getSimpleName() + "]");
        out.println("   PizzaFactory       -> " + pizza + "  [" + pizza.getClass().getSimpleName() + "]");
        out.println("   BebidaFactory      -> " + bebida + "  [" + bebida.getClass().getSimpleName() + "]");
        try {
            fabricas.get(Categoria.BEBIDA).crear("cerveza");
        } catch (ProductoNoDisponibleException e) {
            out.println("   Variante inexistente -> " + e.getMessage());
        }
        boolean mismaInstancia = GeneradorIdPedido.getInstancia() == GeneradorIdPedido.getInstancia();
        out.println(" Singleton: GeneradorIdPedido.getInstancia() siempre es el mismo objeto? " + mismaInstancia);
        out.println(" Singleton: costo de delivery configurado = "
                + Montos.formato(ConfiguracionRestaurante.INSTANCIA.costoDelivery()));
        return burger;
    }

    // ------------------------------------------------------------------ 2. Decorator
    private Producto paso2Extras(Producto burger) {
        titulo(2, "Agregar extras sin una subclase por cada combinación",
                "Decorator (ExtraDecorator: ConQueso, ConTocino, AgrandarCombo)");
        Producto conQueso = new ConQueso(burger);
        Producto conTocino = new ConTocino(conQueso);
        Producto combo = new AgrandarCombo(conTocino);
        out.println("   Base           : " + burger);
        out.println("   + queso        : " + conQueso);
        out.println("   + tocino       : " + conTocino);
        out.println("   + combo        : " + combo);
        out.println(" Cada capa suma su costo; sigue siendo un Producto (LSP).");
        return combo;
    }

    // ------------------------------------------------------------------ 3. Builder + Controlador
    private Pedido paso3CrearPedido(Cliente cliente, Producto combo) {
        titulo(3, "Registrar un pedido con muchos datos opcionales",
                "Builder (PedidoBuilder) + GRASP Controlador (PedidoController) + Creador/Experto (Pedido)");
        Pedido pedido = controlador.crearPedido(cliente, b -> b
                .paraDelivery("Av. Petit Thouars 116, Lima")
                .conReferencia("Frente a la UTP")
                .conNotas("Sin cebolla"));
        controlador.agregarProducto(pedido.id(), combo, 2);
        controlador.agregarProducto(pedido.id(), fabricas.get(Categoria.BEBIDA).crear("chicha"), 1);

        out.println(" controlador.crearPedido(...) -> " + pedido.id() + " | estado: " + pedido.estado());
        imprimirDetalle(pedido);
        return pedido;
    }

    // ------------------------------------------------------------------ 4. Strategy
    private void paso4Descuentos(Pedido pedido) {
        titulo(4, "Aplicar distintas políticas de descuento sin modificar Pedido",
                "Strategy (EstrategiaDescuento)");
        List<EstrategiaDescuento> estrategias = List.of(
                new SinDescuento(),
                new DescuentoEstudiante(),
                new DescuentoCupon("UTP15", Montos.soles("15.00"), Montos.soles("50.00")),
                new DescuentoHappyHour(reloj));
        out.println(" Mismo pedido, distintas estrategias (reloj simulado: " + java.time.LocalTime.now(reloj) + "):");
        for (EstrategiaDescuento estrategia : estrategias) {
            controlador.aplicarDescuento(pedido.id(), estrategia);
            out.printf("   %-42s descuento %-10s total %s%n", estrategia.descripcion(),
                    Montos.formato(pedido.descuento()), Montos.formato(pedido.total()));
        }
        controlador.aplicarDescuento(pedido.id(), new DescuentoEstudiante());
        out.println(" Se queda con: " + pedido.estrategiaDescuento().descripcion()
                + " -> total a pagar " + Montos.formato(pedido.total()));
    }

    // ------------------------------------------------------------------ 5. Adapter
    private void paso5Pagos(Pedido pedido) {
        titulo(5, "Integrar pasarelas externas con interfaces incompatibles",
                "Adapter (PasarelaPago <- YapeAdapter / TarjetaAdapter)");
        YapeApiExterna apiYape = new YapeApiExterna();
        out.println(" YapeApiExterna.solicitarCobro(String celular, int centimos, String glosa) throws ...");
        out.println(" NiubizSDK.authorize(String token, double amount, String currency) : Map<String,String>");
        out.println(" Ambas se usan igual a través de PasarelaPago.cobrar(idPedido, BigDecimal monto):");

        PasarelaPago tarjetaSinFondos = new TarjetaAdapter(new NiubizSDK(), NiubizSDK.TOKEN_SIN_FONDOS);
        mostrarPago(controlador.pagar(pedido.id(), tarjetaSinFondos));
        out.println("   -> el pedido sigue sin pagar: " + !pedido.estaPagado());

        PasarelaPago yape = new YapeAdapter(apiYape, CELULAR_ANA);
        mostrarPago(controlador.pagar(pedido.id(), yape));
        out.println("   -> código de pago registrado en el pedido: " + pedido.codigoPago());
    }

    // ------------------------------------------------------------------ 6. State + Observer
    private void paso6EstadosYNotificaciones(Pedido pedido) {
        titulo(6, "Controlar el flujo de estados y avisar a cliente, cocina y repartidor",
                "State (EstadoPedido) + Observer (ObservadorPedido)");
        out.println(" Cada avance lo decide el estado actual; los observadores reaccionan solos:");
        while (!pedido.estado().esFinal()) {
            out.println(" > controlador.avanzarEstado(\"" + pedido.id() + "\")  [estado actual: "
                    + pedido.estado().nombre() + "]");
            controlador.avanzarEstado(pedido.id());
        }
        out.println(" Estado final: " + pedido.estado().nombre());
    }

    // ------------------------------------------------------------------ 7. State: transiciones inválidas
    private void paso7TransicionesInvalidas(Cliente cliente) {
        titulo(7, "Impedir transiciones inválidas sin un switch gigante",
                "State: cada estado lanza TransicionInvalidaException");
        Pedido sinPagar = controlador.crearPedido(cliente, b -> b.conNotas("Para recoger"));
        controlador.agregarProducto(sinPagar.id(), fabricas.get(Categoria.PIZZA).crear("pepperoni"), 1);
        intentar("Enviar a cocina " + sinPagar.id() + " sin pagar", () -> controlador.avanzarEstado(sinPagar.id()));

        String entregado = controlador.listar().get(0).id();
        intentar("Cancelar " + entregado + " que ya fue Entregado", () -> controlador.cancelar(entregado));

        out.println(" > cancelar " + sinPagar.id() + " (Registrado):");
        controlador.cancelar(sinPagar.id());
        intentar("Agregar productos a " + sinPagar.id() + " cancelado",
                () -> controlador.agregarProducto(sinPagar.id(), fabricas.get(Categoria.BEBIDA).crear("agua"), 1));
    }

    // ------------------------------------------------------------------ 8. Facade
    private void paso8Facade() {
        titulo(8, "Simplificar el flujo completo para un cliente sencillo",
                "Facade (PedidoFacade) sobre fábricas + decoradores + controlador + pasarela");
        Cliente luis = new Cliente("Luis Ramos", "912345678");
        Pedido express = facade.pedidoExpress(luis, "Jr. Ica 450, Lima", Categoria.HAMBURGUESA, "royal",
                List.of(ConQueso::new, AgrandarCombo::new),
                new TarjetaAdapter(new NiubizSDK(), "tok_visa_4242"));
        out.println(" facade.pedidoExpress(...) en UNA llamada -> " + express.id()
                + " | estado: " + express.estado() + " | pagado: " + express.estaPagado());
        imprimirDetalle(express);
    }

    private void cierre() {
        out.println();
        out.println(LINEA);
        out.println(" Pedidos en el repositorio (Fabricación Pura, en memoria):");
        for (Pedido p : controlador.listar()) {
            out.printf("   %-9s %-12s %-16s total %s%n", p.id(), p.cliente().nombre(),
                    p.estado().nombre(), Montos.formato(p.total()));
        }
        out.println(LINEA);
        out.println(" Fin de la demo.");
    }

    // ------------------------------------------------------------------ utilidades de impresión
    private void titulo(int numero, String problema, String patron) {
        out.println();
        out.println(LINEA);
        out.println(" [" + numero + "] PROBLEMA: " + problema);
        out.println("     SOLUCIÓN: " + patron);
        out.println(LINEA);
    }

    private void imprimirDetalle(Pedido pedido) {
        out.println("   Cliente : " + pedido.cliente().nombre() + " | Entrega: " + pedido.entrega().direccion());
        for (LineaPedido linea : pedido.lineas()) {
            out.println("   - " + linea);
        }
        out.println("   Subtotal " + Montos.formato(pedido.subtotal())
                + " | Descuento " + Montos.formato(pedido.descuento())
                + " | Delivery " + Montos.formato(pedido.entrega().costoEnvio())
                + " | TOTAL " + Montos.formato(pedido.total()));
    }

    private void mostrarPago(ResultadoPago resultado) {
        out.println("   " + (resultado.aprobado() ? "[OK]   " : "[RECHAZADO] ") + resultado.medio() + ": "
                + resultado.mensaje()
                + (resultado.codigoOperacion() == null ? "" : " (operación " + resultado.codigoOperacion() + ")"));
    }

    private void intentar(String descripcion, Runnable accion) {
        try {
            accion.run();
            out.println(" > " + descripcion + ": permitido");
        } catch (TransicionInvalidaException e) {
            out.println(" > " + descripcion + ": BLOQUEADO -> " + e.getMessage());
        }
    }
}
