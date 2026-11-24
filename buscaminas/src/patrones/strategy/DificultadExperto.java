package patrones.strategy;

/**
 * Dificultad Experto: tablero 16x30 con 99 minas.
 */
public class DificultadExperto implements IDificultadStrategy {
    @Override
    public String getNombre() {
        return "Experto";
    }

    @Override
    public int getFilas() {
        return 16;
    }

    @Override
    public int getColumnas() {
        return 30;
    }

    @Override
    public int getTotalMinas() {
        return 99;
    }
}
