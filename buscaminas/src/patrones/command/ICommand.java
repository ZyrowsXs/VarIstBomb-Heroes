package patrones.command;

public interface ICommand {
    void ejecutar();
    void deshacer();
    String getDescripcion();
}
