package pe.utp.pedidos.creacional;

import java.util.Set;

/** Se lanza cuando se pide una variante que no está en la carta de la fábrica. */
public class ProductoNoDisponibleException extends RuntimeException {

    public ProductoNoDisponibleException(String variante, Set<String> disponibles) {
        super("No existe la variante '" + variante + "'. Disponibles: " + disponibles);
    }
}
