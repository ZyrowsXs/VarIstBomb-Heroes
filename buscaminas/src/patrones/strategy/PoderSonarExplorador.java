package patrones.strategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import modelo.Celda;
import modelo.Heroe;
import modelo.ResultadoPoder;
import modelo.Tablero;

/**
 * Poder del Explorador: escanea una cuadrícula 3x3 sin revelar celdas y cuenta las minas.
 */
public class PoderSonarExplorador implements IPoderStrategy {
    private static final int COSTO_ENERGIA = 30;

    @Override
    public ResultadoPoder ejecutar(Tablero tablero, int fila, int col, Heroe heroe) {
        if (tablero == null || !tablero.esCoordenadaValida(fila, col)) {
            return new ResultadoPoder(false, "Coordenada fuera de rango.", Collections.emptyList(), 0);
        }
        List<Celda> escaneadas = new ArrayList<>();
        int minasDetectadas = 0;
        for (int df = -1; df <= 1; df++) {
            for (int dc = -1; dc <= 1; dc++) {
                int nf = fila + df;
                int nc = col + dc;
                if (tablero.esCoordenadaValida(nf, nc)) {
                    Celda celda = tablero.getCelda(nf, nc);
                    escaneadas.add(celda);
                    if (celda.esMina()) {
                        minasDetectadas++;
                    }
                }
            }
        }
        return new ResultadoPoder(
                true,
                "Sonar completado: " + minasDetectadas + " mina(s) detectada(s) en el área 3x3.",
                escaneadas,
                COSTO_ENERGIA,
                0,
                true
        );
    }

    @Override
    public String getNombre() {
        return "Sonar Táctico";
    }

    @Override
    public String getDescripcion() {
        return "Escanea una zona 3x3 sin revelar celdas e informa cuántas minas contiene.";
    }

    @Override
    public int getCostoEnergia() {
        return COSTO_ENERGIA;
    }
}
