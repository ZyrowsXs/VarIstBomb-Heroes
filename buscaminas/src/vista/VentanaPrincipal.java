package vista;

import patrones.observer.EventoJuego;
import patrones.observer.IObserver;
import patrones.observer.TipoEventoJuego;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

public class VentanaPrincipal extends JFrame implements IObserver {
    private final TableroPanel tableroPanel = new TableroPanel();
    private final PanelEstadisticas panelEstadisticas = new PanelEstadisticas();
    private final PanelHeroe panelHeroe = new PanelHeroe();
    private final JProgressBar barraCargaAsync = new JProgressBar(0, 100);

    private final JButton btnReiniciar = new JButton("Reiniciar (F2)");
    private final JButton btnDeshacer = new JButton("Deshacer (Ctrl+Z)");
    private final JButton btnRehacer = new JButton("Rehacer (Ctrl+Y)");
    private final JButton btnCambiarHeroe = new JButton("Cambiar Heroe");

    private final JMenuItem itemNuevo = new JMenuItem("Nueva Partida");
    private final JMenuItem itemConfig = new JMenuItem("Dificultad y Tablero...");
    private final JMenuItem itemCargar = new JMenuItem("Cargar Historial (SwingWorker)");
    private final JMenuItem itemRanking = new JMenuItem("Ver Ranking Top 10");
    private final JMenuItem itemSalir = new JMenuItem("Salir");
    private final JMenuItem itemDeshacer = new JMenuItem("Deshacer");
    private final JMenuItem itemRehacer = new JMenuItem("Rehacer");

    public VentanaPrincipal() {
        super("Buscaminas Heroes - UCSM");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        construirMenuBar();
        construirToolbar();

        add(new JScrollPane(tableroPanel), BorderLayout.CENTER);

        JPanel panelDerecho = new JPanel();
        panelDerecho.setLayout(new BoxLayout(panelDerecho, BoxLayout.Y_AXIS));
        panelDerecho.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 8));
        panelDerecho.add(panelEstadisticas);
        panelDerecho.add(Box.createVerticalStrut(10));
        panelDerecho.add(panelHeroe);
        add(panelDerecho, BorderLayout.EAST);

        barraCargaAsync.setStringPainted(true);
        barraCargaAsync.setString("Listo");
        add(barraCargaAsync, BorderLayout.SOUTH);

        setSize(880, 620);
        setLocationRelativeTo(null);
    }

    private void construirMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuArchivo = new JMenu("Archivo");
        menuArchivo.setMnemonic(KeyEvent.VK_A);
        itemNuevo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        itemCargar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        menuArchivo.add(itemNuevo);
        menuArchivo.add(itemConfig);
        menuArchivo.add(itemCargar);
        menuArchivo.add(itemRanking);
        menuArchivo.addSeparator();
        menuArchivo.add(itemSalir);

        JMenu menuJuego = new JMenu("Juego");
        menuJuego.setMnemonic(KeyEvent.VK_J);
        itemDeshacer.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));
        itemRehacer.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK));
        menuJuego.add(itemDeshacer);
        menuJuego.add(itemRehacer);

        menuBar.add(menuArchivo);
        menuBar.add(menuJuego);
        setJMenuBar(menuBar);
    }

    private void construirToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        toolbar.add(btnReiniciar);
        toolbar.add(btnDeshacer);
        toolbar.add(btnRehacer);
        toolbar.add(btnCambiarHeroe);
        add(toolbar, BorderLayout.NORTH);
    }

    public void setEstadoBotonesHistorial(boolean puedeDeshacer, boolean puedeRehacer) {
        btnDeshacer.setEnabled(puedeDeshacer);
        itemDeshacer.setEnabled(puedeDeshacer);
        btnRehacer.setEnabled(puedeRehacer);
        itemRehacer.setEnabled(puedeRehacer);
    }

    public void setAccionesListeners(ActionListener reiniciar, ActionListener deshacer,
                                     ActionListener rehacer, ActionListener cambiarHeroe,
                                     ActionListener config, ActionListener cargar,
                                     ActionListener ranking, ActionListener salir) {
        btnReiniciar.addActionListener(reiniciar);
        itemNuevo.addActionListener(reiniciar);
        btnDeshacer.addActionListener(deshacer);
        itemDeshacer.addActionListener(deshacer);
        btnRehacer.addActionListener(rehacer);
        itemRehacer.addActionListener(rehacer);
        btnCambiarHeroe.addActionListener(cambiarHeroe);
        itemConfig.addActionListener(config);
        itemCargar.addActionListener(cargar);
        itemRanking.addActionListener(ranking);
        itemSalir.addActionListener(salir);
    }

    @Override
    public void actualizar(EventoJuego evento) {
        SwingUtilities.invokeLater(() -> {
            if (evento.getTipo() == TipoEventoJuego.PARTIDA_GANADA) {
                barraCargaAsync.setString("Victoria registrada!");
            } else if (evento.getTipo() == TipoEventoJuego.PARTIDA_PERDIDA) {
                barraCargaAsync.setString("Derrota: mina detonada.");
            }
        });
    }

    public TableroPanel getTableroPanel() { return tableroPanel; }
    public PanelEstadisticas getPanelEstadisticas() { return panelEstadisticas; }
    public PanelHeroe getPanelHeroe() { return panelHeroe; }
    public JProgressBar getBarraCargaAsync() { return barraCargaAsync; }
}
