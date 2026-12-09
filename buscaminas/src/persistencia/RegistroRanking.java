package persistencia;

import java.io.Serializable;

public class RegistroRanking implements Serializable {
    private static final long serialVersionUID = 1L;

    private String fecha;
    private String jugador;
    private String heroe;
    private String dificultad;
    private int tiempoSegundos;
    private String resultado;

    public RegistroRanking(String fecha, String jugador, String heroe,
                           String dificultad, int tiempoSegundos, String resultado) {
        this.fecha = fecha;
        this.jugador = jugador;
        this.heroe = heroe;
        this.dificultad = dificultad;
        this.tiempoSegundos = tiempoSegundos;
        this.resultado = resultado;
    }

    public String getFecha() { return fecha; }
    public String getJugador() { return jugador; }
    public String getHeroe() { return heroe; }
    public String getDificultad() { return dificultad; }
    public int getTiempoSegundos() { return tiempoSegundos; }
    public String getResultado() { return resultado; }
}
