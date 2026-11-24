package excepciones;

/**
 * Excepción checked para errores de persistencia en SQLite o archivos.
 */
public class PersistenciaException extends BuscaminasException {
    public PersistenciaException(String message) {
        super(message);
    }

    public PersistenciaException(String message, Throwable cause) {
        super(message, cause);
    }
}
