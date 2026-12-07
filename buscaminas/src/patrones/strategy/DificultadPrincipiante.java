package patrones.strategy;

/**
 * Dificultad Principiante: tablero 8x8 con 10 minas.
 */
public class DificultadPrincipiante extends DificultadBase {
    @Override
    public String getNombre() {
        return "Principiante";
    }

    @Override
    public int getFilas() {
        return 8;
    }

    @Override
    public int getColumnas() {
        return 8;
    }

    @Override
    public int getTotalMinas() {
        return 10;
    }
}
