package patrones.command;

import modelo.JuegoModelo;

import modelo.ResultadoPoder;

public class ActivarPoderCommand implements ICommand {
    private final JuegoModelo modelo;
    private final int fila;
    private final int col;
    private ResultadoPoder resultado;

    public ActivarPoderCommand(JuegoModelo modelo, int fila, int col) {
        this.modelo = modelo;
        this.fila = fila;
        this.col = col;
    }

    @Override
    public void ejecutar() {
        this.resultado = modelo.activarPoderHeroe(fila, col);
    }

    @Override
    public void deshacer() {
        if (resultado != null && resultado.isExito()) {
            if (!resultado.isEsEscaneoVisual()) {
                modelo.revertirDescubrimiento(resultado.getCeldasAfectadas(), 0);
            }
            modelo.getHeroe().recargarEnergia(resultado.getEnergiaConsumida());
        }
    }

    @Override
    public String getDescripcion() {
        return "Activar poder en (" + fila + ", " + col + ")";
    }
}
