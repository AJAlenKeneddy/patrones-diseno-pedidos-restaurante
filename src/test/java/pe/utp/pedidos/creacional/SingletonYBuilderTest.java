package pe.utp.pedidos.creacional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

import pe.utp.pedidos.modelo.Cliente;
import pe.utp.pedidos.modelo.Montos;
import pe.utp.pedidos.modelo.Pedido;

class SingletonYBuilderTest {

    private static final int HILOS = 8;
    private static final int IDS_POR_HILO = 500;

    @Test
    void singletonDevuelveSiempreLaMismaInstancia() {
        assertSame(GeneradorIdPedido.getInstancia(), GeneradorIdPedido.getInstancia());
        assertSame(ConfiguracionRestaurante.INSTANCIA, ConfiguracionRestaurante.valueOf("INSTANCIA"));
    }

    @Test
    void generadorEsThreadSafeYNoRepiteIds() throws InterruptedException {
        Set<String> ids = ConcurrentHashMap.newKeySet();
        ExecutorService pool = Executors.newFixedThreadPool(HILOS);
        for (int h = 0; h < HILOS; h++) {
            pool.submit(() -> {
                for (int i = 0; i < IDS_POR_HILO; i++) {
                    ids.add(GeneradorIdPedido.getInstancia().siguiente());
                }
            });
        }
        pool.shutdown();
        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
        assertEquals(HILOS * IDS_POR_HILO, ids.size());
    }

    @Test
    void builderConDeliveryAplicaCostoDeConfiguracion() {
        Pedido pedido = PedidoBuilder.nuevo("PED-B1", new Cliente("Luis", "988777666"))
                .paraDelivery("Jr. Lima 456")
                .conReferencia("Frente al parque")
                .conNotas("Sin cebolla")
                .build();

        assertTrue(pedido.entrega().esDelivery());
        assertEquals(ConfiguracionRestaurante.INSTANCIA.costoDelivery(), pedido.entrega().costoEnvio());
        assertEquals("Sin cebolla", pedido.entrega().notas());
    }

    @Test
    void builderSinDireccionEsRecojoEnTiendaSinCosto() {
        Pedido pedido = PedidoBuilder.nuevo("PED-B2", new Cliente("Rosa", "977666555")).build();

        assertFalse(pedido.entrega().esDelivery());
        assertEquals(PedidoBuilder.RECOJO_EN_TIENDA, pedido.entrega().direccion());
        assertEquals(Montos.CERO, pedido.entrega().costoEnvio());
    }
}
