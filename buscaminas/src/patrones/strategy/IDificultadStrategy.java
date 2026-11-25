package patrones.strategy;

/**
 * Estrategia de configuración de dificultad del tablero.
 */
public interface IDificultadStrategy {
    String getNombre();
    int getFilas();
    int getColumnas();
    int getTotalMinas();
}
