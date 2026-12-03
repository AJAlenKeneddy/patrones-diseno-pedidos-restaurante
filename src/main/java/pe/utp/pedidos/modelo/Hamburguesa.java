package pe.utp.pedidos.modelo;

import java.math.BigDecimal;

/** Producto concreto. Se crea mediante HamburguesaFactory, no con new disperso por el código. */
public class Hamburguesa extends ProductoBase {

    public Hamburguesa(String nombre, BigDecimal precio) {
        super(nombre, precio);
    }

    @Override
    public Categoria categoria() {
        return Categoria.HAMBURGUESA;
    }
}
