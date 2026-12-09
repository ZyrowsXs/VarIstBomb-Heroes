package controlador;

import Permanencia.GestorLog;
import Vista.DialogoConfiguracion;
import Vista.DialogoRanking;
import Vista.DialogoSeleccionHeroe;
import Vista.VentanaPrincipal;
import excepciones.BuscaminasException;
import excepciones.PersistenciaException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.Timer;
import modelo.EstadoJuego;
import modelo.Heroe;
import modelo.JuegoModelo;
import patrones.command.ActivarPoderCommand;
import patrones.command.DescubrirCeldaCommand;
import patrones.command.GestorComandos;
import patrones.command.ICommand;
import patrones.command.MarcarBanderaCommand;
import patrones.strategy.DificultadExperto;
import patrones.strategy.DificultadIntermedio;
import patrones.strategy.DificultadPersonalizada;
import patrones.strategy.DificultadPrincipiante;
import patrones.strategy.IDificultadStrategy;
import patrones.strategy.PoderDesactivacionZapador;
import patrones.strategy.PoderPerforacionIngeniero;
import patrones.strategy.PoderRebobinadoCrono;
import patrones.strategy.PoderSonarExplorador;
import persistencia.ArchivoSerializadoDAO;
import persistencia.IPersistenciaDAO;
import persistencia.PartidaDTO;
import persistencia.RegistroRanking;
import persistencia.SQLitePartidaDAO;

public class JuegoController {
    private final JuegoModelo modelo;
    private final VentanaPrincipal vista;
    private final GestorComandos gestorComandos;
    private final IPersistenciaDAO dao;
    private final Timer cronometro;
    private boolean modoPoderActivo = false;
    private int segundosCongelados = 0;
    private String jugadorActual = "Jugador";

    public JuegoController(JuegoModelo modelo, VentanaPrincipal vista, IPersistenciaDAO dao) {
        this.modelo = modelo;
        this.vista = vista;
        this.dao = dao != null ? dao : crearPersistencia();
        this.gestorComandos = new GestorComandos();
        this.cronometro = new Timer(1000, e -> onTickCronometro());
        if (this.vista != null) {
            conectarObservadores();
            conectarEventos();
        }
    }

    public JuegoController(JuegoModelo modelo, GestorComandos gestorCmd, IPersistenciaDAO dao) {
        this.modelo = modelo;
        this.vista = null;
        this.gestorComandos = gestorCmd != null ? gestorCmd : new GestorComandos();
        this.dao = dao;
        this.cronometro = null;
    }

    public static JuegoController iniciarDesdeLogin(String jugador, String nivel, String nombreHeroe, boolean oscuro) {
        IDificultadStrategy estrategia;
        if (nivel != null && nivel.contains("16x16")) {
            estrategia = new DificultadIntermedio();
        } else if (nivel != null && nivel.contains("16x30")) {
            estrategia = new DificultadExperto();
        } else {
            estrategia = new DificultadPrincipiante();
        }
        return construirYMostrar(jugador, estrategia, nombreHeroe, oscuro);
    }

    public static JuegoController iniciarDesdeLoginPersonalizado(String jugador, int filas, int cols, int minas, String nombreHeroe, boolean oscuro) {
        IDificultadStrategy estrategia = new DificultadPersonalizada(filas, cols, minas);
        return construirYMostrar(jugador, estrategia, nombreHeroe, oscuro);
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
        JuegoModelo modelo = new JuegoModelo(estrategia, crearHeroe(nombreHeroe));
        return new JuegoController(modelo, new GestorComandos(), crearPersistencia());
    }

    public static JuegoController crearPartidaPersonalizada(int filas, int cols, int minas, String nombreHeroe) {
        IDificultadStrategy estrategia = new DificultadPersonalizada(filas, cols, minas);
        JuegoModelo modelo = new JuegoModelo(estrategia, crearHeroe(nombreHeroe));
        return new JuegoController(modelo, new GestorComandos(), crearPersistencia());
    }

    private static JuegoController construirYMostrar(String jugador, IDificultadStrategy estrategia, String nombreHeroe, boolean oscuro) {
        GestorLog.registrarAcceso(jugador, estrategia.getNombre() + " heroe " + nombreHeroe);
        Heroe heroe = crearHeroe(nombreHeroe);
        JuegoModelo modelo = new JuegoModelo(estrategia, heroe);
        VentanaPrincipal vista = new VentanaPrincipal();
        JuegoController controller = new JuegoController(modelo, vista, crearPersistencia());
        controller.setJugadorActual(jugador);
        vista.aplicarTema(oscuro);
        controller.iniciar();
        return controller;
    }

    private static IPersistenciaDAO crearPersistencia() {
        try {
            Class.forName("org.sqlite.JDBC");
            return new SQLitePartidaDAO("buscaminas.db");
        } catch (Throwable ex) {
            try {
                return new ArchivoSerializadoDAO();
            } catch (PersistenciaException ignored) {
                return null;
            }
        }
    }

    private static Heroe crearHeroe(String nombreHeroe) {
        if (nombreHeroe != null && nombreHeroe.contains("Zapador")) {
            return new Heroe("Zapador Tactico", "Defensa y Desactivacion", "Traje Antiexplosivos (1 escudo)",
                    new PoderDesactivacionZapador(), 100, true);
        } else if (nombreHeroe != null && nombreHeroe.contains("Ingeniero")) {
            return new Heroe("Ingeniero Geodesta", "Excavacion", "Despeje rapido de zonas seguras",
                    new PoderPerforacionIngeniero(), 100, false);
        } else if (nombreHeroe != null && nombreHeroe.contains("Crono")) {
            return new Heroe("Crono-Tactico", "Control Temporal", "Congela el tiempo durante 30 segundos",
                    new PoderRebobinadoCrono(), 100, false);
        }
        return new Heroe("Explorador Radar", "Reconocimiento", "Ojo Clinico (+10 energia por bandera)",
                new PoderSonarExplorador(), 100, false);
    }

    private void conectarObservadores() {
        modelo.registrarObservador(vista);
        modelo.registrarObservador(vista.getTableroPanel());
        modelo.registrarObservador(vista.getPanelEstadisticas());
        modelo.registrarObservador(vista.getPanelHeroe());
        vista.getPanelEstadisticas().setProveedorMinas(modelo::getMinasRestantes);
    }

    private void conectarEventos() {
        vista.getTableroPanel().setListeners(this::onCeldaClick, this::onBanderaClick);
        vista.getPanelHeroe().addPoderListener(e -> onToggleModoPoder());
        vista.setAccionesListeners(
                e -> onReiniciarPartida(),
                e -> onDeshacer(),
                e -> onRehacer(),
                e -> onCambiarHeroe(),
                e -> onConfigurarDificultad(),
                e -> onCargarHistorialAsync(),
                e -> onVerRanking(),
                e -> onSalir()
        );
    }

    public void setJugadorActual(String jugadorActual) {
        if (jugadorActual != null && !jugadorActual.isBlank()) {
            this.jugadorActual = jugadorActual.trim();
        }
        if (vista != null) {
            vista.getPanelEstadisticas().setJugador(this.jugadorActual);
        }
    }

    public void iniciar() {
        if (vista == null) {
            return;
        }
        vista.getTableroPanel().construirGrid(modelo.getTablero());
        vista.getPanelHeroe().setHeroe(modelo.getHeroe());
        vista.getPanelEstadisticas().actualizarMinas(modelo.getMinasRestantes());
        vista.getPanelEstadisticas().setJugador(jugadorActual);
        actualizarEstadoHistorial();
        vista.setVisible(true);
    }

    private void onTickCronometro() {
        if (segundosCongelados > 0) {
            segundosCongelados--;
            return;
        }
        modelo.incrementarTiempo();
    }

    public void onCeldaClick(int fila, int col) {
        try {
            if (modoPoderActivo) {
                ICommand cmdPoder = new ActivarPoderCommand(modelo, fila, col);
                gestorComandos.ejecutarComando(cmdPoder);
                modoPoderActivo = false;
                if (vista != null) {
                    vista.getPanelHeroe().setModoPoderActivo(false);
                }
                if (modelo.getHeroe().getNombre().contains("Crono")) {
                    segundosCongelados = 30;
                }
                GestorLog.registrar("juego", jugadorActual + " uso poder en " + fila + " " + col);
            } else {
                gestorComandos.ejecutarComando(new DescubrirCeldaCommand(modelo, fila, col));
                GestorLog.registrar("juego", jugadorActual + " abrio casilla en " + fila + " " + col);
            }
            if (cronometro != null && modelo.getEstado() == EstadoJuego.EN_PROGRESO && !cronometro.isRunning()) {
                cronometro.start();
            }
            if (vista != null) {
                verificarFinPartida();
            }
            actualizarEstadoHistorial();
        } catch (BuscaminasException ex) {
            modoPoderActivo = false;
            if (vista != null) {
                vista.getPanelHeroe().setModoPoderActivo(false);
                JOptionPane.showMessageDialog(vista, ex.getMessage(), "Aviso del Juego", JOptionPane.WARNING_MESSAGE);
            } else {
                throw ex;
            }
        }
    }

    public void onBanderaClick(int fila, int col) {
        try {
            gestorComandos.ejecutarComando(new MarcarBanderaCommand(modelo, fila, col));
            GestorLog.registrar("juego", jugadorActual + " cambio marca en " + fila + " " + col);
            actualizarEstadoHistorial();
        } catch (BuscaminasException ex) {
            if (vista != null) {
                JOptionPane.showMessageDialog(vista, ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
            } else {
                throw ex;
            }
        }
    }

    public void onActivarPoder(int fila, int col) {
        gestorComandos.ejecutarComando(new ActivarPoderCommand(modelo, fila, col));
        actualizarEstadoHistorial();
    }

    public void onReiniciar() {
        onReiniciarPartida();
    }

    public void onTick() {
        modelo.incrementarTiempo();
    }

    private void onToggleModoPoder() {
        if (!modelo.getHeroe().tieneEnergiaSuficiente()) {
            JOptionPane.showMessageDialog(vista, "No tienes energia suficiente para usar tu habilidad.");
            return;
        }
        modoPoderActivo = !modoPoderActivo;
        if (vista != null) {
            vista.getPanelHeroe().setModoPoderActivo(modoPoderActivo);
        }
    }

    public void onDeshacer() {
        if (gestorComandos.deshacer()) {
            GestorLog.registrar("juego", jugadorActual + " deshizo jugada");
            actualizarEstadoHistorial();
        }
    }

    public void onRehacer() {
        if (gestorComandos.rehacer()) {
            GestorLog.registrar("juego", jugadorActual + " rehizo jugada");
            actualizarEstadoHistorial();
        }
    }

    public void onReiniciarPartida() {
        if (cronometro != null) {
            cronometro.stop();
        }
        segundosCongelados = 0;
        modoPoderActivo = false;
        if (vista != null) {
            vista.getPanelHeroe().setModoPoderActivo(false);
        }
        gestorComandos.limpiar();
        modelo.reiniciarPartida();
        GestorLog.registrar("juego", jugadorActual + " reinicio la partida");
        actualizarEstadoHistorial();
    }

    private void onCambiarHeroe() {
        List<Heroe> catalogo = List.of(
                crearHeroe("Zapador"),
                crearHeroe("Explorador"),
                crearHeroe("Ingeniero"),
                crearHeroe("Crono")
        );
        DialogoSeleccionHeroe dlg = new DialogoSeleccionHeroe(vista, catalogo);
        dlg.setVisible(true);
        if (dlg.getHeroeSeleccionado() != null) {
            if (cronometro != null) {
                cronometro.stop();
            }
            segundosCongelados = 0;
            modoPoderActivo = false;
            gestorComandos.limpiar();
            modelo.setHeroe(dlg.getHeroeSeleccionado());
            vista.getPanelHeroe().setHeroe(modelo.getHeroe());
            GestorLog.registrar("juego", jugadorActual + " cambio heroe a " + modelo.getHeroe().getNombre());
            actualizarEstadoHistorial();
        }
    }

    private void onConfigurarDificultad() {
        DialogoConfiguracion dlg = new DialogoConfiguracion(vista);
        dlg.setVisible(true);
        if (dlg.getDificultadElegida() != null) {
            if (cronometro != null) {
                cronometro.stop();
            }
            segundosCongelados = 0;
            modoPoderActivo = false;
            gestorComandos.limpiar();
            modelo.setDificultad(dlg.getDificultadElegida());
            GestorLog.registrar("juego", jugadorActual + " cambio dificultad a " + modelo.getDificultad().getNombre());
            actualizarEstadoHistorial();
        }
    }

    private void onCargarHistorialAsync() {
        if (dao == null) {
            JOptionPane.showMessageDialog(vista, "No hay persistencia configurada.");
            return;
        }
        new CargarHistorialWorker(dao, vista.getBarraCargaAsync(), historial ->
                JOptionPane.showMessageDialog(vista, "Se cargaron " + historial.size() + " partidas en segundo plano.")
        ).execute();
    }

    private void onVerRanking() {
        if (dao == null) {
            JOptionPane.showMessageDialog(vista, "No hay persistencia configurada.");
            return;
        }
        try {
            DialogoRanking dlg = new DialogoRanking(vista);
            String dif = modelo.getDificultad().getNombre();
            List<RegistroRanking> top = dao.obtenerTopRecords(dif, 10);
            List<RegistroRanking> historial = convertirPartidasARanking(dao.listarPartidas());
            dlg.setDatos(top, historial);
            dlg.addExportarListener(e -> exportarConChooser());
            dlg.setVisible(true);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(vista, "Error al consultar ranking: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private List<RegistroRanking> convertirPartidasARanking(List<PartidaDTO> partidas) {
        List<RegistroRanking> lista = new ArrayList<>();
        for (PartidaDTO p : partidas) {
            lista.add(new RegistroRanking(
                    p.getIdPartida(),
                    p.getJugador(),
                    p.getDificultad(),
                    p.getTiempoSegundos(),
                    p.getHeroe(),
                    p.getFecha() != null ? p.getFecha() : "",
                    p.getResultado()
            ));
        }
        return lista;
    }

    private void exportarConChooser() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(vista) == JFileChooser.APPROVE_OPTION) {
            try {
                dao.exportarRankingCSV(chooser.getSelectedFile().toPath());
                JOptionPane.showMessageDialog(vista, "Historial exportado correctamente.");
            } catch (PersistenciaException ex) {
                JOptionPane.showMessageDialog(vista, "Error al exportar CSV: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void verificarFinPartida() {
        EstadoJuego est = modelo.getEstado();
        if (est == EstadoJuego.VICTORIA || est == EstadoJuego.DERROTA) {
            if (cronometro != null) {
                cronometro.stop();
            }
            String resTexto = est.name();
            GestorLog.registrar("juego", jugadorActual + " termino partida: " + resTexto + " en " + modelo.getTiempoSegundos() + " s");

            String msg = (est == EstadoJuego.VICTORIA)
                    ? "Victoria en " + modelo.getTiempoSegundos() + " s! Confirma tu nombre para el ranking:"
                    : "Has detonado una mina. Confirma tu nombre para el historial:";
            String nombre = JOptionPane.showInputDialog(vista, msg, jugadorActual);
            if (nombre != null && !nombre.trim().isEmpty()) {
                try {
                    onGuardarResultado(nombre.trim(), resTexto);
                } catch (PersistenciaException ex) {
                    JOptionPane.showMessageDialog(vista, "No se pudo guardar la partida: " + ex.getMessage(),
                            "Error", JOptionPane.WARNING_MESSAGE);
                }
            }
        }
    }

    public void onGuardarResultado(String jugador, String resultado) throws PersistenciaException {
        if (dao == null) {
            return;
        }
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        PartidaDTO dto = new PartidaDTO(
                jugador,
                modelo.getHeroe().getNombre(),
                modelo.getDificultad().getNombre(),
                modelo.getTiempoSegundos(),
                modelo.getTablero().getCeldasReveladas(),
                resultado,
                fecha
        );
        dao.registrarPartida(dto);
    }

    public void onCargarPartidaAsync(int idPartida, JProgressBar barra) {
        new CargarPartidaWorker(dao, idPartida, barra, dto ->
                JOptionPane.showMessageDialog(null, "Partida cargada para jugador: " + dto.getJugador())
        ).execute();
    }

    private void actualizarEstadoHistorial() {
        if (vista != null) {
            vista.setEstadoBotonesHistorial(gestorComandos.puedeDeshacer(), gestorComandos.puedeRehacer());
        }
    }

    private void onSalir() {
        int conf = JOptionPane.showConfirmDialog(vista, "Seguro que deseas salir?",
                "Confirmar Salida", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    public JuegoModelo getModelo() {
        return modelo;
    }

    public VentanaPrincipal getVista() {
        return vista;
    }
}
