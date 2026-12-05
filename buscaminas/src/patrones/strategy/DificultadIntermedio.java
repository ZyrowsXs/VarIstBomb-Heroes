package patrones.strategy;

/**
 * Dificultad Intermedio: tablero 16x16 con 40 minas.
 */
public class DificultadIntermedio extends DificultadBase {
    @Override
    public String getNombre() {
        return "Intermedio";
    }

    @Override
    public int getFilas() {
        return 16;
    }

    @Override
    public int getColumnas() {
        return 16;
    }

    @Override
    public int getTotalMinas() {
        return 40;
    }
}
