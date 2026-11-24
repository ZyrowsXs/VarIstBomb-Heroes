package patrones.strategy;

import modelo.Heroe;
import modelo.ResultadoPoder;
import modelo.Tablero;

/**
 * Estrategia de poder especial de un héroe.
 */
public interface IPoderStrategy {
    ResultadoPoder ejecutar(Tablero tablero, int fila, int col, Heroe heroe);
    String getNombre();
    String getDescripcion();
    int getCostoEnergia();
}
