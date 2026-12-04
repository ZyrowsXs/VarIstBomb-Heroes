package patrones.observer;

/**
 * Interfaz observable implementada por el sujeto del juego.
 */
public interface IObservable {
    void registrarObservador(IObserver obs);
    void removerObservador(IObserver obs);
    void notificarObservadores(EventoJuego evento);
}
