package pe.utp.pedidos.comportamiento.state;

/** // [GoF-State] Estado final: no admite más transiciones. */
public class Cancelado extends EstadoBase {

    public static final String NOMBRE = "Cancelado";

    @Override
    public String nombre() {
        return NOMBRE;
    }

    @Override
    public boolean esFinal() {
        return true;
    }
}
