package pe.utp.pedidos.estructural;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import pe.utp.pedidos.creacional.HamburguesaFactory;
import pe.utp.pedidos.estructural.decorator.AgrandarCombo;
import pe.utp.pedidos.estructural.decorator.ConQueso;
import pe.utp.pedidos.estructural.decorator.ConTocino;
import pe.utp.pedidos.modelo.Categoria;
import pe.utp.pedidos.modelo.Cliente;
import pe.utp.pedidos.modelo.DatosEntrega;
import pe.utp.pedidos.modelo.Montos;
import pe.utp.pedidos.modelo.Pedido;
import pe.utp.pedidos.modelo.Producto;

/** Decorator: el precio y la descripción se acumulan capa por capa. */
class DecoratorTest {

    private final Producto clasica = new HamburguesaFactory().crear("clasica"); // S/ 15.90

    @Test
    void precioSeAcumulaConCadaExtra() {
        Producto conQueso = new ConQueso(clasica);
        Producto conQuesoYTocino = new ConTocino(conQueso);
        Producto combo = new AgrandarCombo(conQuesoYTocino);

        assertEquals(Montos.soles("18.40"), conQueso.precio());
        assertEquals(Montos.soles("21.90"), conQuesoYTocino.precio());
        assertEquals(Montos.soles("29.80"), combo.precio());
    }

    @Test
    void descripcionMuestraTodosLosExtrasEnOrden() {
        Producto doble = new ConQueso(new ConQueso(clasica));
        assertEquals("Hamburguesa Clásica + queso cheddar + queso cheddar", doble.descripcion());
        assertEquals(Montos.soles("20.90"), doble.precio());
    }

    @Test
    void productoDecoradoEsSustituibleEnElPedido() {
        // LSP: Pedido trabaja con Producto sin saber si está decorado
        Pedido pedido = new Pedido("PED-D", new Cliente("Ana", "999111222"),
                new DatosEntrega("Local", null, null, Montos.CERO));
        Producto combo = new AgrandarCombo(new ConTocino(clasica));
        pedido.agregar(combo, 2);

        assertEquals(Categoria.HAMBURGUESA, combo.categoria());
        assertEquals(Montos.soles("54.60"), pedido.subtotal());
    }
}
