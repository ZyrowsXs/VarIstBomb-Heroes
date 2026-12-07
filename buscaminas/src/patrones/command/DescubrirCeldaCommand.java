package patrones.command;

import java.util.Collections;
import java.util.List;
import modelo.Celda;
import modelo.EstadoJuego;
import modelo.JuegoModelo;

/**
 * Comando reversible para descubrir una celda en el tablero.
 */
public class DescubrirCeldaCommand implements ICommand {
    private final JuegoModelo modelo;
    private final int fila;
    private final int col;
    private List<Celda> celdasAfectadas;
    private int energiaGanada;

    public DescubrirCeldaCommand(JuegoModelo modelo, int fila, int col) {
        this.modelo = modelo;
        this.fila = fila;
        this.col = col;
        this.celdasAfectadas = Collections.emptyList();
    }

    @Override
    public void ejecutar() {
        int energiaAntes = modelo.getHeroe().getEnergiaActual();
        this.celdasAfectadas = modelo.descubrirCelda(fila, col);
        int energiaDespues = modelo.getHeroe().getEnergiaActual();
        this.energiaGanada = Math.max(0,energiaDespues-energiaAntes);
    }

    @Override
    public void deshacer() {
        modelo.revertirDescubrimiento(celdasAfectadas, energiaGanada);
    }

    @Override
    public String getDescripcion() {
        return "Descubrir celda (" + fila + "," + col + ")";
    }
}
