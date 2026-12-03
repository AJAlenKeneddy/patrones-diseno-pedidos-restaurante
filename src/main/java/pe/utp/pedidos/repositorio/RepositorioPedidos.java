package pe.utp.pedidos.repositorio;

import java.util.List;
import java.util.Optional;

import pe.utp.pedidos.modelo.Pedido;

/**
 * Persistencia de pedidos.
 * <p>
 * // [SOLID-DIP] El controlador depende de esta interfaz; hoy se usa una implementación en memoria
 * y mañana podría ser JDBC/JPA sin tocar el controlador.
 * // [SOLID-ISP] Solo las tres operaciones que el sistema necesita.
 */
public interface RepositorioPedidos {

    void guardar(Pedido pedido);

    Optional<Pedido> buscarPorId(String id);

    List<Pedido> listar();
}
