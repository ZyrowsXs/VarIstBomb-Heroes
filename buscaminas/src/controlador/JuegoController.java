package controlador;

import excepciones.BuscaminasException;
import modelo.EstadoJuego;
import modelo.Heroe;
import modelo.JuegoModelo;
import modelo.ResultadoPoder;
import patrones.command.ActivarPoderCommand;
import patrones.command.DescubrirCeldaCommand;
import patrones.command.GestorComandos;
import patrones.command.MarcarBanderaCommand;
import patrones.strategy.PoderDesactivacionZapador;
import patrones.strategy.PoderPerforacionIngeniero;
import patrones.strategy.PoderRebobinadoCrono;
import patrones.strategy.PoderSonarExplorador;
import persistencia.ArchivoSerializadoDAO;
import persistencia.IPersistenciaDAO;
import persistencia.PartidaDTO;
import persistencia.RegistroRanking;
import vista.DialogoConfiguracion;
import vista.DialogoRanking;
import vista.DialogoSeleccionHeroe;
import vista.VentanaPrincipal;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class JuegoController {
    private final JuegoModelo modelo;
    private final VentanaPrincipal vista;
    private final GestorComandos gestorComandos;
    private final IPersistenciaDAO dao;
    private final Timer cronometro;
    private boolean modoPoderActivo = false;
    private int segundosCongelados = 0;

    public JuegoController(JuegoModelo modelo, VentanaPrincipal vista, IPersistenciaDAO dao) {
        this.modelo = modelo;
        this.vista = vista;
        this.dao = dao;
        this.gestorComandos = new GestorComandos();
        this.cronometro = new Timer(1000, e -> onTickCronometro());
        conectarObservadores();
        conectarEventos();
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

    public void iniciar() {
        vista.getTableroPanel().construirGrid(modelo.getTablero());
        vista.getPanelHeroe().setHeroe(modelo.getHeroe());
        vista.getPanelEstadisticas().actualizarMinas(modelo.getMinasRestantes());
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
                ActivarPoderCommand cmdPoder = new ActivarPoderCommand(modelo, fila, col);
                gestorComandos.ejecutarComando(cmdPoder);
                modoPoderActivo = false;
                vista.getPanelHeroe().setModoPoderActivo(false);
                vista.getTableroPanel().setModoPoderActivo(false);
                if (modelo.getHeroe().getNombre().contains("Crono")) {
                    segundosCongelados = 30;
                }
            } else {
                gestorComandos.ejecutarComando(new DescubrirCeldaCommand(modelo, fila, col));
            }
            if (modelo.getEstado() == EstadoJuego.EN_PROGRESO && !cronometro.isRunning()) {
                cronometro.start();
            }
            verificarFinPartida();
            actualizarEstadoHistorial();
        } catch (BuscaminasException ex) {
            modoPoderActivo = false;
            vista.getPanelHeroe().setModoPoderActivo(false);
            vista.getTableroPanel().setModoPoderActivo(false);
            JOptionPane.showMessageDialog(vista, ex.getMessage(), "Aviso del Juego", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void onBanderaClick(int fila, int col) {
        try {
            gestorComandos.ejecutarComando(new MarcarBanderaCommand(modelo, fila, col));
            actualizarEstadoHistorial();
        } catch (BuscaminasException ex) {
            JOptionPane.showMessageDialog(vista, ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void onToggleModoPoder() {
        if (!modelo.getHeroe().tieneEnergiaSuficiente()) {
            JOptionPane.showMessageDialog(vista, "No tienes energia suficiente para usar tu habilidad.");
            return;
        }
        modoPoderActivo = !modoPoderActivo;
        vista.getPanelHeroe().setModoPoderActivo(modoPoderActivo);
        vista.getTableroPanel().setModoPoderActivo(modoPoderActivo);
    }

    public void onDeshacer() {
        if (gestorComandos.deshacer()) {
            actualizarEstadoHistorial();
        }
    }

    public void onRehacer() {
        if (gestorComandos.rehacer()) {
            actualizarEstadoHistorial();
        }
    }

    public void onReiniciarPartida() {
        cronometro.stop();
        segundosCongelados = 0;
        modoPoderActivo = false;
        vista.getPanelHeroe().setModoPoderActivo(false);
        vista.getTableroPanel().setModoPoderActivo(false);
        gestorComandos.limpiar();
        modelo.reiniciarPartida();
        actualizarEstadoHistorial();
    }

    private void onCambiarHeroe() {
        List<Heroe> catalogo = List.of(
                new Heroe("Zapador Tactico", "Defensa y Desactivacion", "Traje Antiexplosivos (1 escudo)",
                        new PoderDesactivacionZapador(), 100, true),
                new Heroe("Explorador Radar", "Reconocimiento", "Ojo Clinico (+10 energia por bandera)",
                        new PoderSonarExplorador(), 100, false),
                new Heroe("Ingeniero Geodesta", "Excavacion", "Despeje rapido de zonas seguras",
                        new PoderPerforacionIngeniero(), 100, false),
                new Heroe("Crono-Tactico", "Control Temporal", "Congela el tiempo durante 30 segundos",
                        new PoderRebobinadoCrono(), 100, false)
        );
        DialogoSeleccionHeroe dlg = new DialogoSeleccionHeroe(vista, catalogo);
        dlg.setVisible(true);
        if (dlg.getHeroeSeleccionado() != null) {
            cronometro.stop();
            gestorComandos.limpiar();
            modelo.setHeroe(dlg.getHeroeSeleccionado());
            vista.getPanelHeroe().setHeroe(modelo.getHeroe());
            actualizarEstadoHistorial();
        }
    }

    private void onConfigurarDificultad() {
        DialogoConfiguracion dlg = new DialogoConfiguracion(vista);
        dlg.setVisible(true);
        if (dlg.getDificultadElegida() != null) {
            cronometro.stop();
            gestorComandos.limpiar();
            modelo.setDificultad(dlg.getDificultadElegida());
            actualizarEstadoHistorial();
        }
    }

    private void onCargarHistorialAsync() {
        new CargarPartidaWorker(dao, vista.getBarraCargaAsync(), historial ->
                JOptionPane.showMessageDialog(vista, "Se cargaron " + historial.size() + " partidas en segundo plano.")
        ).execute();
    }

    private void onVerRanking() {
        DialogoRanking dlg = new DialogoRanking(vista);
        String dif = modelo.getDificultad().getNombre();
        List<RegistroRanking> top = dao.obtenerTopRecords(dif, 10);
        List<RegistroRanking> historial = dao.obtenerHistorialCompleto();
        dlg.setDatos(top, historial);
        dlg.addExportarListener(e -> exportarConChooser(dlg.getHistorialActual()));
        dlg.setVisible(true);
    }

    private void exportarConChooser(List<RegistroRanking> registros) {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(vista) == JFileChooser.APPROVE_OPTION) {
            ArchivoSerializadoDAO.exportarACSV(registros, chooser.getSelectedFile());
            JOptionPane.showMessageDialog(vista, "Historial exportado correctamente.");
        }
    }

    private void verificarFinPartida() {
        EstadoJuego est = modelo.getEstado();
        if (est == EstadoJuego.VICTORIA || est == EstadoJuego.DERROTA) {
            cronometro.stop();
            String resTexto = est.name();
            String msg = (est == EstadoJuego.VICTORIA)
                    ? "Victoria en " + modelo.getTiempoSegundos() + " s! Ingresa tu nombre para el ranking:"
                    : "Has detonado una mina. Ingresa tu nombre para el historial:";
            String jugador = JOptionPane.showInputDialog(vista, msg, "Jugador");
            if (jugador != null && !jugador.trim().isEmpty()) {
                String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                PartidaDTO dto = new PartidaDTO(0, fecha, jugador.trim(), modelo.getHeroe().getNombre(),
                        modelo.getDificultad().getNombre(), modelo.getTiempoSegundos(),
                        modelo.getTablero().getCeldasReveladas(), resTexto);
                dao.registrarPartida(dto);
            }
        }
    }

    private void actualizarEstadoHistorial() {
        vista.setEstadoBotonesHistorial(gestorComandos.puedeDeshacer(), gestorComandos.puedeRehacer());
    }

    private void onSalir() {
        int conf = JOptionPane.showConfirmDialog(vista, "Seguro que deseas salir?",
                "Confirmar Salida", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
