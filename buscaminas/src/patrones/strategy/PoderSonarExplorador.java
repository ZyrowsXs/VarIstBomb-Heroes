package patrones.strategy;

import modelo.Celda;
import modelo.Heroe;
import modelo.ResultadoPoder;
import modelo.Tablero;
import java.util.ArrayList;
import java.util.List;

public class PoderSonarExplorador implements IPoderStrategy {
    @Override
    public ResultadoPoder ejecutar(Tablero t, int f, int c, Heroe h) {
        if (!t.esCoordenadaValida(f, c)) {
            return new ResultadoPoder(false, "Coordenada fuera del tablero.", new ArrayList<>(), 0);
        }
        List<Celda> escaneadas = new ArrayList<>();
        int minasDetectadas = 0;
        for (int df = -1; df <= 1; df++) {
            for (int dc = -1; dc <= 1; dc++) {
                int nf = f + df;
                int nc = c + dc;
                if (t.esCoordenadaValida(nf, nc)) {
                    Celda vecina = t.getCelda(nf, nc);
                    escaneadas.add(vecina);
                    if (vecina.esMina()) {
                        minasDetectadas++;
                    }
                }
            }
        }
        return new ResultadoPoder(true,
                "Pulso Sonar 3x3: se detectaron " + minasDetectadas + " mina(s) en la zona.",
                escaneadas, getCostoEnergia(), 0, true);
    }

    @Override public String getNombre() { return "Pulso Sonar 3x3"; }
    @Override public String getDescripcion() { return "Escanea un cuadrante 3x3 sin revelar celdas."; }
    @Override public int getCostoEnergia() { return 30; }
}
