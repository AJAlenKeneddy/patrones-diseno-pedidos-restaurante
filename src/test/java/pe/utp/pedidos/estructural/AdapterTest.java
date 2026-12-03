package pe.utp.pedidos.estructural;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import pe.utp.pedidos.estructural.adapter.PasarelaPago;
import pe.utp.pedidos.estructural.adapter.ResultadoPago;
import pe.utp.pedidos.estructural.adapter.TarjetaAdapter;
import pe.utp.pedidos.estructural.adapter.YapeAdapter;
import pe.utp.pedidos.estructural.adapter.externo.NiubizSDK;
import pe.utp.pedidos.estructural.adapter.externo.YapeApiExterna;
import pe.utp.pedidos.modelo.Montos;

/** Adapter: APIs externas incompatibles se usan a través de la misma interfaz PasarelaPago. */
class AdapterTest {

    private final YapeApiExterna yape = new YapeApiExterna();
    private final NiubizSDK niubiz = new NiubizSDK();

    @Test
    void todasLasPasarelasSeUsanIgualPorLaInterfaz() {
        List<PasarelaPago> pasarelas = List.of(
                new YapeAdapter(yape, "987654321"),
                new TarjetaAdapter(niubiz, "tok_visa_ok"));

        for (PasarelaPago pasarela : pasarelas) {
            ResultadoPago resultado = pasarela.cobrar("PED-A1", Montos.soles("45.80"));
            assertTrue(resultado.aprobado(), pasarela.nombre());
            assertEquals(pasarela.nombre(), resultado.medio());
        }
    }

    @Test
    void yapeTraduceLaExcepcionExternaARechazo() {
        PasarelaPago pasarela = new YapeAdapter(yape, "987654321");
        ResultadoPago resultado = pasarela.cobrar("PED-A2", Montos.soles("650.00")); // > S/ 500

        assertFalse(resultado.aprobado());
        assertTrue(resultado.mensaje().contains("MONTO_FUERA_DE_LIMITE"));
    }

    @Test
    void tarjetaTraduceCodigoDeRespuestaARechazo() {
        PasarelaPago pasarela = new TarjetaAdapter(niubiz, NiubizSDK.TOKEN_SIN_FONDOS);
        ResultadoPago resultado = pasarela.cobrar("PED-A3", Montos.soles("20.00"));

        assertFalse(resultado.aprobado());
        assertTrue(resultado.mensaje().contains(NiubizSDK.CODIGO_SIN_FONDOS));
    }

    @Test
    void codigoDeOperacionLlevaPrefijoDeCadaMedio() {
        assertTrue(new YapeAdapter(yape, "912345678").cobrar("X", Montos.soles("10.00"))
                .codigoOperacion().startsWith("YP-"));
        assertTrue(new TarjetaAdapter(niubiz, "tok_ok").cobrar("X", Montos.soles("10.00"))
                .codigoOperacion().startsWith("NB-"));
    }
}
