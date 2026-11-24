package patrones.strategy;

import java.util.Collections;
import modelo.Heroe;
import modelo.Tablero;

/**
 * Poder del Crono-Agente: congela el tiempo y otorga recargas adicionales de deshacer.
 */
public class PoderRebobinadoCrono implements IPoderStrategy {
    private static final int COSTO_ENERGIA = 45;
    private static final int SEGUNDOS_CONGELADOS = 30;
    private static final int RECARGAS_DESHACER = 2;

    @Override
    public ResultadoPoder ejecutar(Tablero tablero, int fila, int col, Heroe heroe) {
        if (tablero == null) {
            return new ResultadoPoder(false, "Tablero inválido.", Collections.emptyList(), 0, 0, 0);
        }
        return new ResultadoPoder(
                true,
                "Rebobinado temporal: +30s congelados y +2 recargas de deshacer.",
                Collections.emptyList(),
                0,
                SEGUNDOS_CONGELADOS,
                RECARGAS_DESHACER
        );
    }

    @Override
    public String getNombre() {
        return "Rebobinado Temporal";
    }

    @Override
    public String getDescripcion() {
        return "Congela el temporizador 30 segundos y otorga 2 recargas extra para deshacer.";
    }

    @Override
    public int getCostoEnergia() {
        return COSTO_ENERGIA;
    }
}
