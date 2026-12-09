package patrones.command;

import modelo.Celda;
import modelo.JuegoModelo;

public class MarcarBanderaCommand implements ICommand {
    private final JuegoModelo modelo;
    private final int fila;
    private final int col;
    private Celda.Marca marcaPrevia;

    public MarcarBanderaCommand(JuegoModelo modelo, int fila, int col) {
        this.modelo = modelo;
        this.fila = fila;
        this.col = col;
    }

    @Override
    public void ejecutar() {
        Celda c = modelo.getTablero().getCelda(fila, col);
        if (c != null) {
            this.marcaPrevia = c.getMarca();
            modelo.alternarBandera(fila, col);
        }
    }

    @Override
    public void deshacer() {
        if (marcaPrevia != null) {
            modelo.restaurarMarcaCelda(fila, col, marcaPrevia);
        }
    }

    @Override
    public String getDescripcion() {
        return "Marcar bandera (" + fila + ", " + col + ")";
    }
}
