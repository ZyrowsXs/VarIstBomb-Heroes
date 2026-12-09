package persistencia;

import java.io.Serializable;

public class PartidaDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String fecha;
    private String jugador;
    private String heroe;
    private String dificultad;
    private int tiempoSegundos;
    private int celdasDespejadas;
    private String resultado;

    public PartidaDTO() {}

    public PartidaDTO(int id, String fecha, String jugador, String heroe,
                      String dificultad, int tiempoSegundos, int celdasDespejadas, String resultado) {
        this.id = id;
        this.fecha = fecha;
        this.jugador = jugador;
        this.heroe = heroe;
        this.dificultad = dificultad;
        this.tiempoSegundos = tiempoSegundos;
        this.celdasDespejadas = celdasDespejadas;
        this.resultado = resultado;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public String getJugador() { return jugador; }
    public void setJugador(String jugador) { this.jugador = jugador; }
    public String getHeroe() { return heroe; }
    public void setHeroe(String heroe) { this.heroe = heroe; }
    public String getDificultad() { return dificultad; }
    public void setDificultad(String dificultad) { this.dificultad = dificultad; }
    public int getTiempoSegundos() { return tiempoSegundos; }
    public void setTiempoSegundos(int tiempoSegundos) { this.tiempoSegundos = tiempoSegundos; }
    public int getCeldasDespejadas() { return celdasDespejadas; }
    public void setCeldasDespejadas(int celdasDespejadas) { this.celdasDespejadas = celdasDespejadas; }
    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }
}
