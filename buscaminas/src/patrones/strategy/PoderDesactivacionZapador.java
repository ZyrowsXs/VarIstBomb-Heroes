package patrones.strategy;

import modelo.Celda;
import modelo.Heroe;
import modelo.ResultadoPoder;
import modelo.Tablero;
import java.util.Collections;
import java.util.List;

public class PoderDesactivacionZapador implements IPoderStrategy {
    @Override
    public ResultadoPoder ejecutar(Tablero t, int f, int c, Heroe h) {
        Celda celda = t.getCelda(f, c);
        if (celda == null || celda.estaRevelada()) {
            return new ResultadoPoder(false, "Selecciona una celda oculta valida.", Collections.emptyList(), 0);

        }
        if (celda.esMina()) {
            celda.desactivarMina();
            t.registrarMinaDesactivada();
            t.calcularMinasAdyacentes();
            List<Celda> reveladas = t.descubrirEnCascada(f, c);
            return new ResultadoPoder(true, "Mina neutralizada quirurgicamente en (" + f + "," + c + ").",
                    reveladas, getCostoEnergia());
        } else {
            List<Celda> reveladas = t.descubrirEnCascada(f, c);
            return new ResultadoPoder(true, "No habia mina; se despejo la zona normalmente.",
                    reveladas, getCostoEnergia());
        }
    }

    @Override public String getNombre() { return "Desactivacion Quirurgica"; }
    @Override public String getDescripcion() { return "Neutraliza una mina sin detonar y actualiza vecinos."; }
    @Override public int getCostoEnergia() { return 40; }
}
