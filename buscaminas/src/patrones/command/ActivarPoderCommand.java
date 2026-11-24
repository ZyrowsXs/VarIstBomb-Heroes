package patrones.command;

import java.util.ArrayList;
import java.util.List;
import modelo.Celda;
import modelo.EstadoJuego;
import modelo.Heroe;
import modelo.JuegoModelo;
import patrones.strategy.ResultadoPoder;

/**
 * Comando reversible para activar el poder del héroe sobre una coordenada.
 */
public class ActivarPoderCommand implements ICommand {
    private final JuegoModelo modelo;
    private final int fila;
    private final int col;
    private EstadoJuego estadoAnterior;
    private int energiaAntes;
    private List<Celda> celdasARevertir;

    public ActivarPoderCommand(JuegoModelo modelo, int fila, int col) {
        this.modelo = modelo;
        this.fila = fila;
        this.col = col;
        this.celdasARevertir = new ArrayList<>();
    }

    @Override
    public void ejecutar() {
        this.estadoAnterior = modelo.getEstado();
        Heroe heroe = modelo.getHeroe();
        this.energiaAntes = heroe != null ? heroe.getEnergiaActual() : 0;
        this.celdasARevertir = new ArrayList<>();

        int filas = modelo.getTablero().getFilas();
        int cols = modelo.getTablero().getColumna();
        boolean[][] reveladasAntes = new boolean[filas][cols];
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < cols; c++) {
                reveladasAntes[f][c] = modelo.getTablero().getCelda(f, c).estaRevelada();
            }
        }

        ResultadoPoder res = modelo.activarPoder(fila, col);
        if (res != null && res.isExito()) {
            for (Celda c : res.getCeldasAfectadas()) {
                if (!reveladasAntes[c.getFila()][c.getColumna()] && c.estaRevelada()) {
                    celdasARevertir.add(c);
                }
            }
        }
    }

    @Override
    public void deshacer() {
        modelo.revertirCeldas(celdasARevertir, estadoAnterior);
        Heroe heroe = modelo.getHeroe();
        if (heroe != null) {
            int faltante = energiaAntes - heroe.getEnergiaActual();
            if (faltante > 0) {
                heroe.recargarEnergia(faltante);
            }
        }
    }

    @Override
    public String getDescripcion() {
        return "Activar poder en (" + fila + "," + col + ")";
    }
}
