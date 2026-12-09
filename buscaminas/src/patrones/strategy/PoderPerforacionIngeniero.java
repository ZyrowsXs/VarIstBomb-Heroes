package patrones.strategy;

import modelo.Celda;
import modelo.Heroe;
import modelo.ResultadoPoder;
import modelo.Tablero;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PoderPerforacionIngeniero implements IPoderStrategy {
    @Override
    public ResultadoPoder ejecutar(Tablero t, int f, int c, Heroe h) {
        List<Celda> candidatas = new ArrayList<>();
        for (int r = 0; r < t.getFilas(); r++) {
            for (int col = 0; col < t.getColumnas(); col++) {
                Celda celda = t.getCelda(r, col);
                if (!celda.estaRevelada() && !celda.esMina() && !celda.tieneBandera()) {
                    candidatas.add(celda);
                }
            }
        }
        if (candidatas.isEmpty()) {
            return new ResultadoPoder(false, "No quedan celdas seguras por descubrir.", Collections.emptyList(), 0);
        }
        Collections.shuffle(candidatas);
        int limite = Math.min(3, candidatas.size());
        List<Celda> reveladas = new ArrayList<>();
        for (int i = 0; i < limite; i++) {
            Celda elegida = candidatas.get(i);
            reveladas.addAll(t.descubrirEnCascada(elegida.getFila(), elegida.getColumna()));
        }
        return new ResultadoPoder(true,
                "Safe Sweep despejo " + reveladas.size() + " celda(s) segura(s).",
                reveladas, getCostoEnergia());
    }

    @Override public String getNombre() { return "Perforacion Guiada (Safe Sweep)"; }
    @Override public String getDescripcion() { return "Descubre automaticamente hasta 3 celdas seguras."; }
    @Override public int getCostoEnergia() { return 50; }
}
