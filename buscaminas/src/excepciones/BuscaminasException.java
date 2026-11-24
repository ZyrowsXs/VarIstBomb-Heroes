package excepciones;

public class BuscaminasException extends RuntimeException {
    public BuscaminasException(String mensaje)
    {
        super(mensaje);
    }
    public BuscaminasException(String mensaje, Throwable causa)
    {
        super(mensaje,causa);
    }
    
}
