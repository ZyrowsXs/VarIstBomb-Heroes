package patrones.observer;

/**
 * Tipos de eventos emitidos por JuegoModelo hacia los observadores.
 */
public enum TipoEventoJuego {
    CELDA_REVELADA,
    BANDERA_CAMBIADA,
    PODER_ACTIVADO,
    TIEMPO_ACTUALIZADO,
    ENERGIA_ACTUALIZADA,
    PARTIDA_GANADA,
    PARTIDA_PERDIDA,
    PARTIDA_REINICIADA,
    DESHACER_REALIZADO,
    PARTIDA_INICIADA
}
