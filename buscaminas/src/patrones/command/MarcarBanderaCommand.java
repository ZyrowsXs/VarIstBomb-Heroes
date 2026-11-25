package patrones.command;

import modelo.Celda;
import modelo.JuegoModelo;

/**
 * Comando reversible para alternar una bandera en una celda.
 */
public class MarcarBanderaCommand implements ICommand {
    private final JuegoModelo modelo;
    private final int fila;
    private final int col;
    private boolean teniaBanderaAntes;

    public MarcarBanderaCommand(JuegoModelo modelo, int fila, int col) {
        this.modelo = modelo;
        this.fila = fila;
        this.col = col;
    }

    @Override
    public void ejecutar() {
        Celda celda = modelo.getTablero().getCelda(fila, col);
        this.teniaBanderaAntes = celda != null && celda.tieneBandera();
        modelo.alternarBandera(fila, col);
    }

    @Override
    public void deshacer() {
        Celda celda = modelo.getTablero().getCelda(fila, col);
        if (celda != null && celda.tieneBandera() != teniaBanderaAntes) {
            modelo.alternarBandera(fila, col);
        }
    }

    @Override
    public String getDescripcion() {
        return "Alternar bandera en (" + fila + "," + col + ")";
    }
}
