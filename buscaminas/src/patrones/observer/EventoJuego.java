package patrones.observer;

public class EventoJuego {
    private final TipoEventoJuego tipo;
    private final String mensaje;
    private final Object datos;

    public EventoJuego(TipoEventoJuego tipo, String mensaje, Object datos) {
        this.tipo = tipo;
        this.mensaje = mensaje;
        this.datos = datos;
    }

    public TipoEventoJuego getTipo() { return tipo; }
    public String getMensaje() { return mensaje; }
    public Object getDatos() { return datos; }
}
