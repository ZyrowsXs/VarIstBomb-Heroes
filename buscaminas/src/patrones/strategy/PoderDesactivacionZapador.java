package patrones.strategy;

import java.util.Collections;
import java.util.List;
import modelo.Celda;
import modelo.Heroe;
import modelo.ResultadoPoder;
import modelo.Tablero;

/**
 * Poder del Zapador: desactiva una mina en la celda objetivo o revela en cascada si es segura.
 */
public class PoderDesactivacionZapador implements IPoderStrategy {
    private static final int COSTO_ENERGIA = 40;

    @Override
    public ResultadoPoder ejecutar(Tablero tablero, int fila, int col, Heroe heroe) {
        if (tablero == null || !tablero.esCoordenadaValida(fila, col)) {
            return new ResultadoPoder(false, "Coordenada fuera de rango.", Collections.emptyList(), 0);
        }
        Celda celda = tablero.getCelda(fila, col);
        if (celda.estaRevelada()) {
            return new ResultadoPoder(false, "La celda ya está revelada.", Collections.emptyList(), 0);
        }
        if (celda.esMina()) {
            if (celda.tieneBandera()) {
                celda.alternarMarca();
            }
            celda.desactivarMina();
            celda.revelar();
            tablero.calcularMinasAdyacentes();
            return new ResultadoPoder(true, "Mina desactivada con éxito.", List.of(celda), COSTO_ENERGIA);
        }
        List<Celda> reveladas = tablero.descubrirEnCascada(fila, col);
        if (reveladas.isEmpty()) {
            return new ResultadoPoder(false, "No se pudo revelar la celda (tiene bandera).", Collections.emptyList(), 0);
        }
        return new ResultadoPoder(true, "Celda segura revelada en cascada.", reveladas, COSTO_ENERGIA);
    }

    @Override
    public String getNombre() {
        return "Desactivación Táctica";
    }

    @Override
    public String getDescripcion() {
        return "Desactiva una mina oculta sin detonarla o revela la zona segura.";
    }

    @Override
    public int getCostoEnergia() {
        return COSTO_ENERGIA;
    }
}
