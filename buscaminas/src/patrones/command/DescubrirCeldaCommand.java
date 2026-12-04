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
    private EstadoJuego estadoAnterior;

    public DescubrirCeldaCommand(JuegoModelo modelo, int fila, int col) {
        this.modelo = modelo;
        this.fila = fila;
        this.col = col;
        this.celdasAfectadas = Collections.emptyList();
    }

    @Override
    public void ejecutar() {
        this.estadoAnterior = modelo.getEstado();
        this.celdasAfectadas = modelo.descubrirCelda(fila, col);
    }

    @Override
    public void deshacer() {
        modelo.revertirCeldas(celdasAfectadas, estadoAnterior);
    }

    @Override
    public String getDescripcion() {
        return "Descubrir celda (" + fila + "," + col + ")";
    }
}
