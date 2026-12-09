package excepciones;

public class PoderSinEnergiaException extends BuscaminasException {
    private final int energiaRequerida;
    private final int energiaActual;

    public PoderSinEnergiaException(int energiaRequerida, int energiaActual) {
        super("Energia insuficiente para activar el poder. Requerida: "
                + energiaRequerida + ", Actual: " + energiaActual);
        this.energiaRequerida = energiaRequerida;
        this.energiaActual = energiaActual;
    }

    public int getEnergiaRequerida() { return energiaRequerida; }
    public int getEnergiaActual() { return energiaActual; }
}
