package pe.utp.pedidos.comportamiento.state;

/** // [GoF-State] Estado final: no admite más transiciones. */
public class Entregado extends EstadoBase {

    public static final String NOMBRE = "Entregado";

    @Override
    public String nombre() {
        return NOMBRE;
    }

    @Override
    public boolean esFinal() {
        return true;
    }
}
