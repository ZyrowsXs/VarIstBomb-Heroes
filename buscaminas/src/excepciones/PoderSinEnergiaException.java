package excepciones;

/**
 * Excepción lanzada cuando un héroe intenta activar su poder sin energía suficiente.
 */
public class PoderSinEnergiaException extends RuntimeException {
    private final int costoRequerido;
    private final int energiaActual;

    public PoderSinEnergiaException(int costoRequerido, int energiaActual) {
        super("Energía insuficiente para activar el poder. Requerida: " + costoRequerido + ", actual: " + energiaActual);
        this.costoRequerido = costoRequerido;
        this.energiaActual = energiaActual;
    }

    public int getCostoRequerido() {
        return costoRequerido;
    }

    public int getEnergiaActual() {
        return energiaActual;
    }
}
