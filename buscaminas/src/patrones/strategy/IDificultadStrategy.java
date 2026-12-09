package patrones.strategy;

import modelo.Tablero;

public interface IDificultadStrategy {
    int getFilas();
    int getColumnas();
    int getTotalMinas();
    String getNombre();
    void distribuirMinas(Tablero tablero, int primerClicF, int primerClicC);
}
