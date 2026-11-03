package modelo;

import java.util.List;

public class Tablero {
    private int filas;
    private int columnas;
    private int totalMinas;
    private Celda[] celda;
    private int celdasReveladas;

    public void inicializar(int primerF,Celda primerC)
    {
        
    }

    public Celda[] getCelda(int fila, int columna)
    {
        return this.celda;
    }

    public List<Celda> descubrirEnCascada(int fila, int columna)
    {
        return  (List<Celda>) this.celda;
    }

}
