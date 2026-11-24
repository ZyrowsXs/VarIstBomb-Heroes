package patrones.observer;

/**
 * Interfaz observadora para recibir notificaciones de eventos del juego.
 */
public interface IObserver {
    void actualizar(EventoJuego evento);
}
