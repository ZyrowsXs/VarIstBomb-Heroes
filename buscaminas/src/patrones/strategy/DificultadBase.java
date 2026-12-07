package patrones.strategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import modelo.Tablero;

public class DificultadBase  implements IDificultadStrategy{
    @Override 
    public void distribuirMinas(Tablero tablero, int primerF, int primerC)
    {
        List<int[]> candidatas = new ArrayList<>();
        for (int f = 0; f < tablero.getFilas(); f++)
        {
            for(int c = 0; c < tablero.getColumnas(); c++)
            {
                if(Math.abs(f - primerF) <= 1 && Math.abs(c - primerC) <= 1)
                {
                    continue;
                }
                candidatas.add(new int[]{f,c});
            }
        }

        Collections.shuffle(candidatas);
        int cantidad = Math.min(getTotalMinas(),candidatas.size());
        for (int i = 0; i < cantidad ; i++)
        {
            int[] coord = candidatas.get(i);
            tablero.getCelda(coord[0], coord[1]).setEsMina(true);
        }
    }
        @Override
    public String getNombre() {
        return "Experto";
    }

    @Override
    public int getFilas() {
        return 16;
    }

    @Override
    public int getColumnas() {
        return 30;
    }

    @Override
    public int getTotalMinas() {
        return 99;
    }
}
