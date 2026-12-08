package controlador;

import excepciones.PersistenciaException;
import java.time.LocalDateTime;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import modelo.Heroe;
import modelo.JuegoModelo;
import patrones.command.ActivarPoderCommand;
import patrones.command.DescubrirCeldaCommand;
import patrones.command.GestorComandos;
import patrones.command.ICommand;
import patrones.strategy.DificultadExperto;
import patrones.strategy.DificultadIntermedio;
import patrones.strategy.DificultadPersonalizada;
import patrones.strategy.DificultadPrincipiante;
import patrones.strategy.IDificultadStrategy;
import patrones.strategy.PoderDesactivacionZapador;
import patrones.strategy.PoderPerforacionIngeniero;
import patrones.strategy.PoderRebobinadoCrono;
import patrones.strategy.PoderSonarExplorador;
import persistencia.IPersistenciaDAO;
import persistencia.PartidaDTO;
import persistencia.SQLitePartidaDAO;

public class JuegoController {
    private final JuegoModelo modelo;
    private final GestorComandos gestorCmd;
    private final IPersistenciaDAO dao;

    public JuegoController(JuegoModelo modelo, GestorComandos gestorCmd, IPersistenciaDAO dao) {
        this.modelo = modelo;
        this.gestorCmd = gestorCmd;
        this.dao = dao;
    }

    public static JuegoController crearPartida(String nivel, String nombreHeroe) {
        IDificultadStrategy estrategia;
        if (nivel != null && nivel.contains("16x16")) {
            estrategia = new DificultadIntermedio();
        } else if (nivel != null && nivel.contains("16x30")) {
            estrategia = new DificultadExperto();
        } else {
            estrategia = new DificultadPrincipiante();
        }
        return construirControlador(estrategia, nombreHeroe);
    }

    public static JuegoController crearPartidaPersonalizada(int filas, int columnas, int minas, String nombreHeroe) {
        IDificultadStrategy estrategia = new DificultadPersonalizada(filas, columnas, minas);
        return construirControlador(estrategia, nombreHeroe);
    }

    private static JuegoController construirControlador(IDificultadStrategy estrategia, String nombreHeroe) {
        Heroe heroe = crearHeroe(nombreHeroe);
        JuegoModelo modelo = new JuegoModelo(estrategia, heroe);
        GestorComandos gestorCmd = new GestorComandos();
        IPersistenciaDAO dao = null;
        try {
            dao = new SQLitePartidaDAO();
        } catch (PersistenciaException ex) {
            dao = null;
        }
        return new JuegoController(modelo, gestorCmd, dao);
    }

    private static Heroe crearHeroe(String nombreHeroe) {
        if ("Zapador".equals(nombreHeroe)) {
            return new Heroe("Zapador", "Desactivador", "Escudo antiexplosivos", new PoderDesactivacionZapador(), 100, true);
        } else if ("Ingeniero".equals(nombreHeroe)) {
            return new Heroe("Ingeniero", "Perforador", "Revela celdas seguras", new PoderPerforacionIngeniero(), 100, false);
        } else if ("Crono-Agente".equals(nombreHeroe)) {
            return new Heroe("Crono-Agente", "Temporal", "Congela el tiempo", new PoderRebobinadoCrono(), 100, false);
        }
        return new Heroe("Explorador", "Rastreador", "Escanea zona 3x3", new PoderSonarExplorador(), 100, false);
    }

    public void onCeldaClick(int fila, int col) {
        ICommand cmd = new DescubrirCeldaCommand(modelo, fila, col);
        gestorCmd.ejecutarComando(cmd);
    }

    public void onBanderaClick(int fila, int col) {
        modelo.alternarBandera(fila, col);
    }

    public void onActivarPoder(int fila, int col) {
        ICommand cmd = new ActivarPoderCommand(modelo, fila, col);
        gestorCmd.ejecutarComando(cmd);
    }

    public void onReiniciar() {
        gestorCmd.limpiar();
        modelo.reiniciarPartida();
    }

    public void onTick() {
        modelo.incrementarTiempo();
    }

    public void onDeshacer() {
        if (gestorCmd.puedeDeshacer()) {
            gestorCmd.deshacer();
        }
    }

    public void onRehacer() {
        if (gestorCmd.puedeRehacer()) {
            gestorCmd.rehacer();
        }
    }

    public void onGuardarResultado(String jugador, String resultado) throws PersistenciaException {
        if (dao == null) {
            return;
        }
        Heroe h = modelo.getHeroe();
        PartidaDTO dto = new PartidaDTO(
            jugador,
            h.getNombre(),
            modelo.getDificultad().getNombre(),
            modelo.getTiempoSegundos(),
            modelo.getTablero().getCeldasReveladas(),
            resultado,
            LocalDateTime.now().toString()
        );
        dao.registrarPartida(dto);
    }

    public void onCargarPartidaAsync(int idPartida, JProgressBar barra) {
        new CargarPartidaWorker(dao, idPartida, barra, dto -> {
            JOptionPane.showMessageDialog(null, "Partida cargada para jugador: " + dto.getJugador());
        }).execute();
    }

    public JuegoModelo getModelo() {
        return modelo;
    }
}