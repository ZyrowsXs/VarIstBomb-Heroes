package modelo;

import excepciones.PoderSinEnergiaException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import patrones.observer.EventoJuego;
import patrones.observer.IObservable;
import patrones.observer.IObserver;
import patrones.observer.TipoEventoJuego;
import patrones.strategy.IDificultadStrategy;
import patrones.strategy.ResultadoPoder;

/**
 * Modelo principal del juego Buscaminas Heroes (Sujeto Observable en MVC estricto).
 */
public class JuegoModelo implements IObservable {
    private Tablero tablero;
    private Heroe heroe;
    private EstadoJuego estado;
    private IDificultadStrategy dificultad;
    private final List<IObserver> observadores;
    private int tiempoSegundos;
    private int minasRestantes;
    private boolean partidaIniciada;

    public JuegoModelo(IDificultadStrategy dificultad, Heroe heroe) {
        this.dificultad = dificultad;
        this.heroe = heroe;
        this.observadores = new ArrayList<>();
        inicializarEstado();
    }

    private void inicializarEstado() {
        this.tablero = new Tablero(dificultad.getFilas(), dificultad.getColumnas(), dificultad.getTotalMinas());
        this.estado = EstadoJuego.NO_INICIADO;
        this.tiempoSegundos = 0;
        this.minasRestantes = dificultad.getTotalMinas();
        this.partidaIniciada = false;
    }

    public void reiniciarPartida() {
        inicializarEstado();
        notificarObservadores(new EventoJuego(TipoEventoJuego.PARTIDA_REINICIADA, "Partida reiniciada.", null));
    }

    public List<Celda> descubrirCelda(int f, int c) {
        if (estado == EstadoJuego.GANADO || estado == EstadoJuego.PERDIDO || estado == EstadoJuego.PAUSADO) {
            return Collections.emptyList();
        }
        if (!tablero.esCoordenadaValida(f, c)) {
            return Collections.emptyList();
        }
        if (!partidaIniciada) {
            tablero.inicializar(f, c);
            partidaIniciada = true;
            estado = EstadoJuego.EN_CURSO;
        }
        Celda celda = tablero.getCelda(f, c);
        if (celda.estaRevelada() || celda.tieneBandera()) {
            return Collections.emptyList();
        }
        if (celda.esMina()) {
            if (heroe != null && heroe.consumirEscudo()) {
                notificarObservadores(new EventoJuego(
                        TipoEventoJuego.CELDA_REVELADA,
                        "¡Escudo del héroe absorbió la mina en (" + f + "," + c + ")!",
                        Collections.emptyList()
                ));
                return Collections.emptyList();
            }
            celda.revelar();
            estado = EstadoJuego.PERDIDO;
            List<Celda> afectada = List.of(celda);
            notificarObservadores(new EventoJuego(
                    TipoEventoJuego.PARTIDA_PERDIDA,
                    "Mina detonada en (" + f + "," + c + ").",
                    afectada
            ));
            return afectada;
        }

        List<Celda> reveladas = tablero.descubrirEnCascada(f, c);
        if (!reveladas.isEmpty()) {
            notificarObservadores(new EventoJuego(TipoEventoJuego.CELDA_REVELADA, "Celdas reveladas.", reveladas));
            if (tablero.todasSegurasDescubiertas()) {
                estado = EstadoJuego.GANADO;
                notificarObservadores(new EventoJuego(TipoEventoJuego.PARTIDA_GANADA, "¡Partida ganada!", reveladas));
            }
        }
        return reveladas;
    }

    public void alternarBandera(int f, int c) {
        if (estado == EstadoJuego.GANADO || estado == EstadoJuego.PERDIDO || estado == EstadoJuego.PAUSADO) {
            return;
        }
        if (!tablero.esCoordenadaValida(f, c)) {
            return;
        }
        Celda celda = tablero.getCelda(f, c);
        if (celda.estaRevelada()) {
            return;
        }
        boolean teniaBandera = celda.tieneBandera();
        celda.alternarBandera();
        minasRestantes += teniaBandera ? 1 : -1;
        notificarObservadores(new EventoJuego(
                TipoEventoJuego.BANDERA_CAMBIADA,
                "Bandera " + (teniaBandera ? "removida" : "colocada") + " en (" + f + "," + c + ").",
                celda
        ));
    }

    public ResultadoPoder activarPoder(int f, int c) throws PoderSinEnergiaException {
        if (estado == EstadoJuego.GANADO || estado == EstadoJuego.PERDIDO || estado == EstadoJuego.PAUSADO) {
            return new ResultadoPoder(false, "La partida no está activa.", Collections.emptyList(), 0, 0, 0);
        }
        if (heroe == null) {
            return new ResultadoPoder(false, "No hay héroe asignado.", Collections.emptyList(), 0, 0, 0);
        }
        if (!partidaIniciada && tablero.esCoordenadaValida(f, c)) {
            tablero.inicializar(f, c);
            partidaIniciada = true;
            estado = EstadoJuego.EN_CURSO;
        }
        ResultadoPoder resultado = heroe.ejecutarPoder(tablero, f, c);
        notificarObservadores(new EventoJuego(TipoEventoJuego.PODER_ACTIVADO, resultado.getMensaje(), resultado));
        notificarObservadores(new EventoJuego(
                TipoEventoJuego.ENERGIA_ACTUALIZADA,
                "Energía actual: " + heroe.getEnergiaActual(),
                heroe.getEnergiaActual()
        ));
        if (resultado.isExito() && tablero.todasSegurasDescubiertas()) {
            estado = EstadoJuego.GANADO;
            notificarObservadores(new EventoJuego(TipoEventoJuego.PARTIDA_GANADA, "¡Partida ganada!", resultado));
        }
        return resultado;
    }

    public void revertirCeldas(List<Celda> celdas, EstadoJuego estadoAnterior) {
        if (celdas != null) {
            for (Celda celda : celdas) {
                celda.ocultar();
            }
        }
        if (estadoAnterior != null) {
            this.estado = estadoAnterior;
        }
        notificarObservadores(new EventoJuego(TipoEventoJuego.DESHACER_REALIZADO, "Jugada revertida.", celdas));
    }

    public void avanzarTiempo(int segundos) {
        if (estado == EstadoJuego.EN_CURSO && segundos > 0) {
            this.tiempoSegundos += segundos;
            notificarObservadores(new EventoJuego(
                    TipoEventoJuego.TIEMPO_ACTUALIZADO,
                    "Tiempo: " + this.tiempoSegundos + "s",
                    this.tiempoSegundos
            ));
        }
    }

    @Override
    public void registrarObservador(IObserver obs) {
        if (obs != null && !observadores.contains(obs)) {
            observadores.add(obs);
        }
    }

    @Override
    public void removerObservador(IObserver obs) {
        observadores.remove(obs);
    }

    @Override
    public void notificarObservadores(EventoJuego evento) {
        for (IObserver obs : new ArrayList<>(observadores)) {
            obs.actualizar(evento);
        }
    }

    public Tablero getTablero() {
        return tablero;
    }

    public Heroe getHeroe() {
        return heroe;
    }

    public EstadoJuego getEstado() {
        return estado;
    }

    public int getMinasRestantes() {
        return minasRestantes;
    }

    public int getTiempoSegundos() {
        return tiempoSegundos;
    }

    public IDificultadStrategy getDificultad() {
        return dificultad;
    }
}
