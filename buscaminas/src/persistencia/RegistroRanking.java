package persistencia;

import java.io.Serializable;

/**
 * Representa un registro del ranking de mejores tiempos.
 */
public class RegistroRanking implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idRecord;
    private String jugador;
    private String dificultad;
    private int tiempoSegundos;
    private String heroe;
    private String fecha;
    private String resultado = "VICTORIA";

    public RegistroRanking() {
    }

    public RegistroRanking(String jugador, String dificultad, int tiempoSegundos, String heroe, String fecha) {
        this(0, jugador, dificultad, tiempoSegundos, heroe, fecha, "VICTORIA");
    }

    public RegistroRanking(int idRecord, String jugador, String dificultad, int tiempoSegundos, String heroe, String fecha) {
        this(idRecord, jugador, dificultad, tiempoSegundos, heroe, fecha, "VICTORIA");
    }

    public RegistroRanking(int idRecord, String jugador, String dificultad, int tiempoSegundos, String heroe, String fecha, String resultado) {
        this.idRecord = idRecord;
        this.jugador = jugador;
        this.dificultad = dificultad;
        this.tiempoSegundos = tiempoSegundos;
        this.heroe = heroe;
        this.fecha = fecha;
        this.resultado = resultado != null ? resultado : "VICTORIA";
    }

    public int getIdRecord() {
        return idRecord;
    }

    public void setIdRecord(int idRecord) {
        this.idRecord = idRecord;
    }

    public String getJugador() {
        return jugador;
    }

    public void setJugador(String jugador) {
        this.jugador = jugador;
    }

    public String getDificultad() {
        return dificultad;
    }

    public void setDificultad(String dificultad) {
        this.dificultad = dificultad;
    }

    public int getTiempoSegundos() {
        return tiempoSegundos;
    }

    public void setTiempoSegundos(int tiempoSegundos) {
        this.tiempoSegundos = tiempoSegundos;
    }

    public String getHeroe() {
        return heroe;
    }

    public void setHeroe(String heroe) {
        this.heroe = heroe;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }
}
