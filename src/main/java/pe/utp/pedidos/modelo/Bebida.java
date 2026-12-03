package pe.utp.pedidos.modelo;

import java.math.BigDecimal;

/** Producto concreto. Se crea mediante BebidaFactory. */
public class Bebida extends ProductoBase {

    public Bebida(String nombre, BigDecimal precio) {
        super(nombre, precio);
    }

    @Override
    public Categoria categoria() {
        return Categoria.BEBIDA;
    }
}
