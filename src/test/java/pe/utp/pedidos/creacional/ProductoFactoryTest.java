package pe.utp.pedidos.creacional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;

import org.junit.jupiter.api.Test;

import pe.utp.pedidos.modelo.Bebida;
import pe.utp.pedidos.modelo.Categoria;
import pe.utp.pedidos.modelo.Hamburguesa;
import pe.utp.pedidos.modelo.Montos;
import pe.utp.pedidos.modelo.Pizza;
import pe.utp.pedidos.modelo.Producto;

/** Factory Method: cada fábrica crea su producto concreto sin if/else en el cliente. */
class ProductoFactoryTest {

    @Test
    void cadaFabricaCreaSuTipoConcreto() {
        assertInstanceOf(Hamburguesa.class, new HamburguesaFactory().crear("clasica"));
        assertInstanceOf(Pizza.class, new PizzaFactory().crear("hawaiana"));
        assertInstanceOf(Bebida.class, new BebidaFactory().crear("chicha"));
    }

    @Test
    void elClienteSoloConoceLaAbstraccion() {
        Map<Categoria, ProductoFactory> fabricas = Map.of(
                Categoria.HAMBURGUESA, new HamburguesaFactory(),
                Categoria.PIZZA, new PizzaFactory());

        Producto producto = fabricas.get(Categoria.PIZZA).crear("  PEPPERONI ");

        assertEquals("Pizza Pepperoni", producto.nombre());
        assertEquals(Montos.soles("34.90"), producto.precio());
        assertEquals(Categoria.PIZZA, producto.categoria());
    }

    @Test
    void varianteInexistenteLanzaExcepcion() {
        ProductoFactory fabrica = new BebidaFactory();
        assertThrows(ProductoNoDisponibleException.class, () -> fabrica.crear("cerveza"));
    }
}
