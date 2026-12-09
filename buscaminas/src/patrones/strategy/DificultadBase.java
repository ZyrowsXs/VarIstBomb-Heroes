package patrones.strategy;

import modelo.Tablero;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class DificultadBase implements IDificultadStrategy {
    @Override
    public void distribuirMinas(Tablero tablero, int primerClicF, int primerClicC) {
        List<int[]> candidatas = new ArrayList<>();
        for (int f = 0; f < tablero.getFilas(); f++) {
            for (int c = 0; c < tablero.getColumnas(); c++) {
                if (Math.abs(f - primerClicF) <= 1 && Math.abs(c - primerClicC) <= 1) {
                    continue; // Regla Primer Clic Seguro (zona 3x3 protegida)
                }
                candidatas.add(new int[]{f, c});
            }
        }
        Collections.shuffle(candidatas);
        int cantidad = Math.min(getTotalMinas(), candidatas.size());
        for (int i = 0; i < cantidad; i++) {
            int[] coord = candidatas.get(i);
            tablero.getCelda(coord[0], coord[1]).setEsMina(true);
        }
    }

    @Override
    public String toString() {
        return getNombre() + " (" + getFilas() + "x" + getColumnas() + ", " + getTotalMinas() + " minas)";
    }
}
