package pe.utp.pedidos.creacional;

import static pe.utp.pedidos.modelo.Montos.soles;

import java.util.Map;

import pe.utp.pedidos.modelo.Hamburguesa;
import pe.utp.pedidos.modelo.Producto;

/** // [GoF-FactoryMethod] Creador concreto: produce Hamburguesa. */
public class HamburguesaFactory extends ProductoFactory {

    private static final Map<String, ItemCarta> CARTA = Map.of(
            "clasica", new ItemCarta("Hamburguesa Clásica", soles("15.90")),
            "royal", new ItemCarta("Hamburguesa Royal", soles("19.90")),
            "parrillera", new ItemCarta("Hamburguesa Parrillera", soles("22.50")));

    @Override
    protected Map<String, ItemCarta> carta() {
        return CARTA;
    }

    @Override
    protected Producto instanciar(ItemCarta item) {
        return new Hamburguesa(item.nombre(), item.precio());
    }
}
