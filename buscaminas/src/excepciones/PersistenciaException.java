package excepciones;

public class PersistenciaException extends BuscaminasException{
    public PersistenciaException(String mensaje)
    {
        super(mensaje);
    }
    public PersistenciaException(String mensaje, Throwable causa){
        super(mensaje,causa);
    }
}
