package patrones.strategy;

import modelo.Tablero;
/**
 * Estrategia de configuración de dificultad del tablero.
 */
public interface IDificultadStrategy {
    String getNombre();
    int getFilas();
    int getColumnas();
    int getTotalMinas();
    void distribuirMinas(Tablero tablero, int primerF, int primerC);
}
