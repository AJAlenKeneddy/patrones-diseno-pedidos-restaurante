package pe.utp.pedidos.creacional;

import static pe.utp.pedidos.modelo.Montos.soles;

import java.util.Map;

import pe.utp.pedidos.modelo.Bebida;
import pe.utp.pedidos.modelo.Producto;

/** // [GoF-FactoryMethod] Creador concreto: produce Bebida. */
public class BebidaFactory extends ProductoFactory {

    private static final Map<String, ItemCarta> CARTA = Map.of(
            "gaseosa", new ItemCarta("Gaseosa 500 ml", soles("4.00")),
            "chicha", new ItemCarta("Chicha morada 1 L", soles("8.50")),
            "agua", new ItemCarta("Agua mineral", soles("2.50")));

    @Override
    protected Map<String, ItemCarta> carta() {
        return CARTA;
    }

    @Override
    protected Producto instanciar(ItemCarta item) {
        return new Bebida(item.nombre(), item.precio());
    }
}
