package patrones.command;

/**
 * Interfaz Command para encapsular acciones reversibles del juego.
 */
public interface ICommand {
    void ejecutar();
    void deshacer();
    String getDescripcion();
}
