package pe.utp.pedidos.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** GRASP Experto y Creador: Pedido y LineaPedido calculan lo que conocen. */
class PedidoTest {

    private Pedido nuevoPedido(String costoEnvio) {
        return new Pedido("PED-T", new Cliente("Ana", "999111222"),
                new DatosEntrega("Av. Siempre Viva 123", null, null, Montos.soles(costoEnvio)));
    }

    @Test
    void lineaCalculaSuImporteYPedidoSuSubtotal() {
        Pedido pedido = nuevoPedido("5.00");
        pedido.agregar(new Hamburguesa("Clásica", Montos.soles("15.90")), 2);
        pedido.agregar(new Bebida("Chicha morada", Montos.soles("4.50")), 1);

        assertEquals(Montos.soles("31.80"), pedido.lineas().get(0).importe());
        assertEquals(Montos.soles("36.30"), pedido.subtotal());
        assertEquals(Montos.soles("41.30"), pedido.total());
    }

    @Test
    void cantidadInvalidaEsRechazada() {
        Pedido pedido = nuevoPedido("0.00");
        assertThrows(IllegalArgumentException.class,
                () -> pedido.agregar(new Bebida("Agua", Montos.soles("2.00")), 0));
    }
}
