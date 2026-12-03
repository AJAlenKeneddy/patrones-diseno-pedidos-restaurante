package pe.utp.pedidos.comportamiento;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

import pe.utp.pedidos.comportamiento.strategy.DescuentoCupon;
import pe.utp.pedidos.comportamiento.strategy.DescuentoEstudiante;
import pe.utp.pedidos.comportamiento.strategy.DescuentoHappyHour;
import pe.utp.pedidos.comportamiento.strategy.EstrategiaDescuento;
import pe.utp.pedidos.comportamiento.strategy.SinDescuento;
import pe.utp.pedidos.modelo.Bebida;
import pe.utp.pedidos.modelo.Cliente;
import pe.utp.pedidos.modelo.DatosEntrega;
import pe.utp.pedidos.modelo.Montos;
import pe.utp.pedidos.modelo.Pedido;

/** Strategy: el Pedido cambia de política de descuento sin modificar su código. */
class StrategyTest {

    private static final ZoneId LIMA = ZoneId.of("America/Lima");
    private static final BigDecimal CIEN = Montos.soles("100.00");

    private static Clock relojALas(int hora, int minuto) {
        Instant instante = LocalDate.of(2026, 12, 6).atTime(LocalTime.of(hora, minuto)).atZone(LIMA).toInstant();
        return Clock.fixed(instante, LIMA);
    }

    @Test
    void cadaEstrategiaCalculaSuDescuento() {
        assertEquals(Montos.CERO, new SinDescuento().calcular(CIEN));
        assertEquals(Montos.soles("10.00"), new DescuentoEstudiante().calcular(CIEN));
        assertEquals(Montos.soles("15.00"),
                new DescuentoCupon("UTP15", Montos.soles("15.00"), Montos.soles("50.00")).calcular(CIEN));
    }

    @Test
    void cuponNoAplicaPorDebajoDelMinimo() {
        EstrategiaDescuento cupon = new DescuentoCupon("UTP15", Montos.soles("15.00"), Montos.soles("50.00"));
        assertEquals(Montos.CERO, cupon.calcular(Montos.soles("49.99")));
    }

    @Test
    void happyHourDependeDeLaHora() {
        assertEquals(Montos.soles("20.00"), new DescuentoHappyHour(relojALas(16, 30)).calcular(CIEN));
        assertEquals(Montos.CERO, new DescuentoHappyHour(relojALas(18, 0)).calcular(CIEN));
        assertEquals(Montos.CERO, new DescuentoHappyHour(relojALas(12, 0)).calcular(CIEN));
    }

    @Test
    void pedidoUsaLaEstrategiaAsignadaEnTiempoDeEjecucion() {
        Pedido pedido = new Pedido("PED-S", new Cliente("Ana", "999111222"),
                new DatosEntrega("Local", null, null, Montos.CERO));
        pedido.agregar(new Bebida("Jarra de chicha", Montos.soles("25.00")), 4); // 100.00

        assertEquals(Montos.soles("100.00"), pedido.total());
        pedido.aplicarDescuento(new DescuentoEstudiante());
        assertEquals(Montos.soles("90.00"), pedido.total());
        pedido.aplicarDescuento(new DescuentoCupon("UTP15", Montos.soles("15.00"), Montos.soles("50.00")));
        assertEquals(Montos.soles("85.00"), pedido.total());
    }

    @Test
    void elDescuentoNuncaSuperaElSubtotal() {
        Pedido pedido = new Pedido("PED-S2", new Cliente("Ana", "999111222"),
                new DatosEntrega("Local", null, null, Montos.CERO));
        pedido.agregar(new Bebida("Agua", Montos.soles("2.50")), 1);
        pedido.aplicarDescuento(new EstrategiaDescuento() { // estrategia "abusiva" ad hoc (OCP)
            @Override
            public BigDecimal calcular(BigDecimal subtotal) {
                return Montos.soles("99.00");
            }

            @Override
            public String descripcion() {
                return "Descuento exagerado";
            }
        });

        assertEquals(Montos.CERO, pedido.total());
    }
}
