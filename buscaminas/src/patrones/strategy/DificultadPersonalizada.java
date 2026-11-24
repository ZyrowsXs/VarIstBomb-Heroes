package patrones.strategy;

/**
 * Dificultad Personalizada con validación de dimensiones y cantidad de minas.
 */
public class DificultadPersonalizada implements IDificultadStrategy {
    private final int filas;
    private final int columnas;
    private final int totalMinas;

    public DificultadPersonalizada(int filas, int columnas, int totalMinas) {
        if (filas < 4 || columnas < 4) {
            throw new IllegalArgumentException("Las dimensiones mínimas son 4x4.");
        }
        int maxMinas = (filas * columnas) - 10;
        if (totalMinas < 1 || totalMinas > maxMinas) {
            throw new IllegalArgumentException("Las minas deben estar entre 1 y " + maxMinas + " (dejando zona segura inicial).");
        }
        this.filas = filas;
        this.columnas = columnas;
        this.totalMinas = totalMinas;
    }

    @Override
    public String getNombre() {
        return "Personalizada";
    }

    @Override
    public int getFilas() {
        return filas;
    }

    @Override
    public int getColumnas() {
        return columnas;
    }

    @Override
    public int getTotalMinas() {
        return totalMinas;
    }
}
