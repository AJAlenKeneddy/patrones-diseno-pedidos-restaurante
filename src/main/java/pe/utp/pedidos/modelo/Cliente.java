package pe.utp.pedidos.modelo;

import java.util.Objects;

/** Datos del cliente que realiza el pedido (objeto de valor inmutable). */
public record Cliente(String nombre, String celular) {

    public Cliente {
        Objects.requireNonNull(nombre, "nombre");
        Objects.requireNonNull(celular, "celular");
    }
}
