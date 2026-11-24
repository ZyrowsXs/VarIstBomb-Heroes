package excepciones;

public class PartidaFinalizadaException extends BuscaminasException {
    public PartidaFinalizadaException(String estadoActual)
    {
        super("No se pueden realizar jugadas porque la partida esta en estado: " + estadoActual);
    }
}
