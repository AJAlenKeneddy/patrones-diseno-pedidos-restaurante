package pe.utp.pedidos.repositorio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import pe.utp.pedidos.modelo.Pedido;

/**
 * // [GRASP-FabricacionPura] Clase "inventada" que no representa nada del dominio del restaurante;
 * existe para sacar la persistencia de Pedido y mantenerlo cohesivo ([SOLID-SRP]).
 */
public class PedidoRepositorioEnMemoria implements RepositorioPedidos {

    private final Map<String, Pedido> pedidos = new LinkedHashMap<>();

    @Override
    public synchronized void guardar(Pedido pedido) {
        pedidos.put(pedido.id(), pedido);
    }

    @Override
    public synchronized Optional<Pedido> buscarPorId(String id) {
        return Optional.ofNullable(pedidos.get(id));
    }

    @Override
    public synchronized List<Pedido> listar() {
        return new ArrayList<>(pedidos.values());
    }
}
