package persistencia;

import java.io.Serializable;

/**
 * Objeto de transferencia de datos para persistir y recuperar partidas.
 */
public class PartidaDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idPartida;
    private int idJugador;
    private String jugador;
    private String heroe;
    private String dificultad;
    private int tiempoSegundos;
    private int celdasDespejadas;
    private String resultado;
    private String fecha;

    // Estado opcional para guardado/reanudacion completa en archivo
    private int filas;
    private int columnas;
    private int totalMinas;
    private int energiaActual;
    private int energiaMaxima;
    private boolean escudoDisponible;
    private String celdasSnapshot;

    public PartidaDTO() {
    }

    public PartidaDTO(String jugador, String heroe, String dificultad, int tiempoSegundos, int celdasDespejadas, String resultado, String fecha) {
        this.jugador = jugador;
        this.heroe = heroe;
        this.dificultad = dificultad;
        this.tiempoSegundos = tiempoSegundos;
        this.celdasDespejadas = celdasDespejadas;
        this.resultado = resultado;
        this.fecha = fecha;
    }

    public int getIdPartida() {
        return idPartida;
    }

    public void setIdPartida(int idPartida) {
        this.idPartida = idPartida;
    }

    public int getIdJugador() {
        return idJugador;
    }

    public void setIdJugador(int idJugador) {
        this.idJugador = idJugador;
    }

    public String getJugador() {
        return jugador;
    }

    public void setJugador(String jugador) {
        this.jugador = jugador;
    }

    public String getHeroe() {
        return heroe;
    }

    public void setHeroe(String heroe) {
        this.heroe = heroe;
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

    public int getCeldasDespejadas() {
        return celdasDespejadas;
    }

    public void setCeldasDespejadas(int celdasDespejadas) {
        this.celdasDespejadas = celdasDespejadas;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public int getFilas() {
        return filas;
    }

    public void setFilas(int filas) {
        this.filas = filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public void setColumnas(int columnas) {
        this.columnas = columnas;
    }

    public int getTotalMinas() {
        return totalMinas;
    }

    public void setTotalMinas(int totalMinas) {
        this.totalMinas = totalMinas;
    }

    public int getEnergiaActual() {
        return energiaActual;
    }

    public void setEnergiaActual(int energiaActual) {
        this.energiaActual = energiaActual;
    }

    public int getEnergiaMaxima() {
        return energiaMaxima;
    }

    public void setEnergiaMaxima(int energiaMaxima) {
        this.energiaMaxima = energiaMaxima;
    }

    public boolean isEscudoDisponible() {
        return escudoDisponible;
    }

    public void setEscudoDisponible(boolean escudoDisponible) {
        this.escudoDisponible = escudoDisponible;
    }

    public String getCeldasSnapshot() {
        return celdasSnapshot;
    }

    public void setCeldasSnapshot(String celdasSnapshot) {
        this.celdasSnapshot = celdasSnapshot;
    }
}
