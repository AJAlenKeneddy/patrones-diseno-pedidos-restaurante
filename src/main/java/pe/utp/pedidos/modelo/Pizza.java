package pe.utp.pedidos.modelo;

import java.math.BigDecimal;

/** Producto concreto. Se crea mediante PizzaFactory. */
public class Pizza extends ProductoBase {

    public Pizza(String nombre, BigDecimal precio) {
        super(nombre, precio);
    }

    @Override
    public Categoria categoria() {
        return Categoria.PIZZA;
    }
}
