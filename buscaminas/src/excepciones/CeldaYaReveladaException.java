package excepciones;

public class CeldaYaReveladaException extends BuscaminasException{
    private final int fila;
    private final int columna;

    public CeldaYaReveladaException(int fila, int columna)
    {
        super("La celda (" + fila + ", " + columna + ") ya se encuentra revelada.");
        this.fila = fila;
        this.columna = columna;
    }

    public int getFila() {return this.fila;}
    public int getColumna() {return this.columna;}
}
