package vista;

import patrones.observer.EventoJuego;
import patrones.observer.IObserver;
import patrones.observer.TipoEventoJuego;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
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
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

public class VentanaPrincipal extends JFrame implements IObserver {
    private final TableroPanel tableroPanel = new TableroPanel();
    private final PanelEstadisticas panelEstadisticas = new PanelEstadisticas();
    private final PanelHeroe panelHeroe = new PanelHeroe();
    private final JProgressBar barraCargaAsync = new JProgressBar(0, 100);
    private final JScrollPane scrollPane = new JScrollPane(tableroPanel);
    private final JPanel panelDerecho = new JPanel();
    private final JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
    private final JMenuBar menuBar = new JMenuBar();

    private final JButton btnReiniciar = new JButton("Reiniciar (F2)");
    private final JButton btnDeshacer = new JButton("Deshacer (Ctrl+Z)");
    private final JButton btnRehacer = new JButton("Rehacer (Ctrl+Y)");
    private final JButton btnCambiarHeroe = new JButton("Cambiar Heroe");
    private final JButton btnTema = new JButton("Modo Claro");

    private final JMenu menuArchivo = new JMenu("Archivo");
    private final JMenu menuJuego = new JMenu("Juego");
    private final JMenu menuVer = new JMenu("Ver");

    private final JMenuItem itemNuevo = new JMenuItem("Nueva Partida");
    private final JMenuItem itemConfig = new JMenuItem("Dificultad y Tablero...");
    private final JMenuItem itemCargar = new JMenuItem("Cargar Historial (SwingWorker)");
    private final JMenuItem itemRanking = new JMenuItem("Ver Ranking Top 10");
    private final JMenuItem itemSalir = new JMenuItem("Salir");
    private final JMenuItem itemDeshacer = new JMenuItem("Deshacer");
    private final JMenuItem itemRehacer = new JMenuItem("Rehacer");
    private final JMenuItem itemTema = new JMenuItem("Alternar Tema Claro/Oscuro");

    public VentanaPrincipal() {
        super("Buscaminas Heroes - UCSM");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        construirMenuBar();
        construirToolbar();
        configurarAtajoF2();

        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        panelDerecho.setLayout(new BoxLayout(panelDerecho, BoxLayout.Y_AXIS));
        panelDerecho.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 8));
        panelDerecho.setPreferredSize(new Dimension(275, 0));
        panelDerecho.setMinimumSize(new Dimension(275, 0));
        panelDerecho.add(panelEstadisticas);
        panelDerecho.add(Box.createVerticalStrut(10));
        panelDerecho.add(panelHeroe);
        add(panelDerecho, BorderLayout.EAST);

        barraCargaAsync.setStringPainted(true);
        barraCargaAsync.setString("Listo");
        add(barraCargaAsync, BorderLayout.SOUTH);

        setMinimumSize(new Dimension(860, 560));
        setSize(1080, 680);
        setLocationRelativeTo(null);

        aplicarTema();
    }

    private void construirMenuBar() {
        menuArchivo.setMnemonic(KeyEvent.VK_A);
        itemNuevo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        itemCargar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        menuArchivo.add(itemNuevo);
        menuArchivo.add(itemConfig);
        menuArchivo.add(itemCargar);
        menuArchivo.add(itemRanking);
        menuArchivo.addSeparator();
        menuArchivo.add(itemSalir);

        menuJuego.setMnemonic(KeyEvent.VK_J);
        itemDeshacer.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));
        itemRehacer.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK));
        menuJuego.add(itemDeshacer);
        menuJuego.add(itemRehacer);

        menuVer.setMnemonic(KeyEvent.VK_V);
        itemTema.addActionListener(e -> alternarYAplicarTema());
        menuVer.add(itemTema);

        menuBar.add(menuArchivo);
        menuBar.add(menuJuego);
        menuBar.add(menuVer);
        setJMenuBar(menuBar);
    }

    private void construirToolbar() {
        btnTema.addActionListener(e -> alternarYAplicarTema());
        toolbar.add(btnReiniciar);
        toolbar.add(btnDeshacer);
        toolbar.add(btnRehacer);
        toolbar.add(btnCambiarHeroe);
        toolbar.add(btnTema);
        add(toolbar, BorderLayout.NORTH);
    }

    private void configurarAtajoF2() {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "reiniciarPartida");
        getRootPane().getActionMap().put("reiniciarPartida", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                btnReiniciar.doClick();
            }
        });
    }

    private void alternarYAplicarTema() {
        GestorTema.alternarTema();
        aplicarTema();
    }

    public void aplicarTema() {
        getContentPane().setBackground(GestorTema.fondo());
        panelDerecho.setBackground(GestorTema.fondo());

        scrollPane.setBackground(GestorTema.fondo());
        scrollPane.getViewport().setBackground(GestorTema.fondo());

        toolbar.setBackground(GestorTema.panel());
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, GestorTema.borde()));

        GestorTema.estilizarBoton(btnReiniciar);
        GestorTema.estilizarBoton(btnDeshacer);
        GestorTema.estilizarBoton(btnRehacer);
        GestorTema.estilizarBoton(btnCambiarHeroe);
        btnTema.setText(GestorTema.isOscuro() ? "Modo Claro" : "Modo Oscuro");
        GestorTema.estilizarBoton(btnTema);

        menuBar.setBackground(GestorTema.panel());
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, GestorTema.borde()));
        for (JMenu menu : new JMenu[]{menuArchivo, menuJuego, menuVer}) {
            menu.setFont(GestorTema.fuente(Font.PLAIN, 12));
            menu.setForeground(GestorTema.texto());
            menu.setBackground(GestorTema.panel());
            for (int i = 0; i < menu.getItemCount(); i++) {
                JMenuItem item = menu.getItem(i);
                if (item != null) {
                    item.setFont(GestorTema.fuente(Font.PLAIN, 12));
                    item.setBackground(GestorTema.panel());
                    item.setForeground(GestorTema.texto());
                    item.setOpaque(true);
                }
            }
        }
        itemTema.setText(GestorTema.isOscuro() ? "Cambiar a Modo Claro" : "Cambiar a Modo Oscuro");

        barraCargaAsync.setFont(GestorTema.fuente(Font.PLAIN, 11));
        barraCargaAsync.setBackground(GestorTema.panel());
        barraCargaAsync.setForeground(GestorTema.ENERGIA);
        barraCargaAsync.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, GestorTema.borde()));

        tableroPanel.aplicarTema();
        panelEstadisticas.aplicarTema();
        panelHeroe.aplicarTema();

        repaint();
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
            } else if (evento.getTipo() == TipoEventoJuego.PARTIDA_REINICIADA) {
                barraCargaAsync.setValue(0);
                barraCargaAsync.setString("Listo");
            }
        });
    }

    public TableroPanel getTableroPanel() { return tableroPanel; }
    public PanelEstadisticas getPanelEstadisticas() { return panelEstadisticas; }
    public PanelHeroe getPanelHeroe() { return panelHeroe; }
    public JProgressBar getBarraCargaAsync() { return barraCargaAsync; }
}
