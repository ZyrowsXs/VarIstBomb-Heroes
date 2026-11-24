package excepciones;

/**
 * Excepción base del dominio Buscaminas Heroes.
 */
public class BuscaminasException extends Exception {
    public BuscaminasException(String message) {
        super(message);
    }

    public BuscaminasException(String message, Throwable cause) {
        super(message, cause);
    }
}
