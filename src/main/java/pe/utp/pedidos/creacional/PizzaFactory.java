package pe.utp.pedidos.creacional;

import static pe.utp.pedidos.modelo.Montos.soles;

import java.util.Map;

import pe.utp.pedidos.modelo.Pizza;
import pe.utp.pedidos.modelo.Producto;

/** // [GoF-FactoryMethod] Creador concreto: produce Pizza. */
public class PizzaFactory extends ProductoFactory {

    private static final Map<String, ItemCarta> CARTA = Map.of(
            "americana", new ItemCarta("Pizza Americana", soles("29.90")),
            "hawaiana", new ItemCarta("Pizza Hawaiana", soles("32.90")),
            "pepperoni", new ItemCarta("Pizza Pepperoni", soles("34.90")));

    @Override
    protected Map<String, ItemCarta> carta() {
        return CARTA;
    }

    @Override
    protected Producto instanciar(ItemCarta item) {
        return new Pizza(item.nombre(), item.precio());
    }
}
