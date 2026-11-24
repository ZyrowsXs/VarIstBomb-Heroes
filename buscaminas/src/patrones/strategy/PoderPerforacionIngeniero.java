package patrones.strategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import modelo.Celda;
import modelo.Heroe;
import modelo.Tablero;

/**
 * Poder del Ingeniero: revela hasta 3 celdas seguras ocultas sin detonar minas.
 */
public class PoderPerforacionIngeniero implements IPoderStrategy {
    private static final int COSTO_ENERGIA = 50;
    private static final int MAX_CELDAS = 3;

    @Override
    public ResultadoPoder ejecutar(Tablero tablero, int fila, int col, Heroe heroe) {
        if (tablero == null) {
            return new ResultadoPoder(false, "Tablero inválido.", Collections.emptyList(), 0, 0, 0);
        }
        Set<Celda> celdasAfectadas = new LinkedHashSet<>();
        int acciones = 0;
        // Priorizar vecindad 3x3 alrededor de (fila, col)
        for (int df = -1; df <= 1 && acciones < MAX_CELDAS; df++) {
            for (int dc = -1; dc <= 1 && acciones < MAX_CELDAS; dc++) {
                int nf = fila + df;
                int nc = col + dc;
                if (tablero.esCoordenadaValida(nf, nc)
                        && intentarRevelarSegura(tablero, tablero.getCelda(nf, nc), celdasAfectadas)) {
                    acciones++;
                }
            }
        }
        // Completar hasta 3 acciones seguras en el resto del tablero si hace falta
        for (int f = 0; f < tablero.getFilas() && acciones < MAX_CELDAS; f++) {
            for (int c = 0; c < tablero.getColumna() && acciones < MAX_CELDAS; c++) {
                if (intentarRevelarSegura(tablero, tablero.getCelda(f, c), celdasAfectadas)) {
                    acciones++;
                }
            }
        }
        if (celdasAfectadas.isEmpty()) {
            return new ResultadoPoder(false, "No hay celdas seguras ocultas disponibles.", Collections.emptyList(), 0, 0, 0);
        }
        return new ResultadoPoder(
                true,
                "Perforación completada: " + celdasAfectadas.size() + " celda(s) segura(s) revelada(s).",
                new ArrayList<>(celdasAfectadas),
                0,
                0,
                0
        );
    }

    private boolean intentarRevelarSegura(Tablero tablero, Celda celda, Set<Celda> celdasAfectadas) {
        if (celda != null && !celda.esMina() && !celda.estaRevelada() && !celda.tieneBandera()) {
            List<Celda> reveladas = tablero.descubrirEnCascada(celda.getFila(), celda.getColumna());
            if (!reveladas.isEmpty()) {
                celdasAfectadas.addAll(reveladas);
                return true;
            }
        }
        return false;
    }

    @Override
    public String getNombre() {
        return "Perforación Segura";
    }

    @Override
    public String getDescripcion() {
        return "Revela hasta 3 celdas seguras ocultas sin riesgo de detonar minas.";
    }

    @Override
    public int getCostoEnergia() {
        return COSTO_ENERGIA;
    }
}
