package patrones.strategy;

import modelo.Heroe;
import modelo.ResultadoPoder;
import modelo.Tablero;
import java.util.Collections;

public class PoderRebobinadoCrono implements IPoderStrategy {
    @Override
    public ResultadoPoder ejecutar(Tablero t, int f, int c, Heroe h) {
        return new ResultadoPoder(true,
                "Congelamiento Temporal activado: cronometro detenido por 30 segundos.",
                Collections.emptyList(), getCostoEnergia(), 30, false);
    }

    @Override public String getNombre() { return "Congelamiento Temporal"; }
    @Override public String getDescripcion() { return "Detiene el reloj durante 30 segundos sin penalizacion."; }
    @Override public int getCostoEnergia() { return 45; }
}
