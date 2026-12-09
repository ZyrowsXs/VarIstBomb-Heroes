package patrones.observer;

public interface IObservable {
    void registrarObservador(IObserver obs);
    void removerObservador(IObserver obs);
    void notificarObservadores(EventoJuego evento);
}
