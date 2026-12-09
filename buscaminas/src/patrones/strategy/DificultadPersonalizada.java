package patrones.strategy;

import excepciones.BuscaminasException;

public class DificultadPersonalizada extends DificultadBase {
    private final int filas;
    private final int columnas;
    private final int minas;

    public DificultadPersonalizada(int filas, int columnas, int minas) {
        if (filas < 5 || filas > 40 || columnas < 5 || columnas > 40) {
            throw new BuscaminasException("Las dimensiones deben estar entre 5 y 40.");
        }
        int maxMinas = (filas * columnas) - 9;
        if (minas < 1 || minas > maxMinas) {
            throw new BuscaminasException("El numero de minas debe estar entre 1 y " + maxMinas);
        }
        this.filas = filas;
        this.columnas = columnas;
        this.minas = minas;
    }

    @Override public int getFilas() { return filas; }
    @Override public int getColumnas() { return columnas; }
    @Override public int getTotalMinas() { return minas; }
    @Override public String getNombre() { return "Personalizada"; }
}
