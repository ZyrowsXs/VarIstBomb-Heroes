package Vista;

import Permanencia.GestorLog;
import controlador.JuegoController;
import excepciones.BuscaminasException;
import excepciones.PersistenciaException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import modelo.Celda;
import modelo.EstadoJuego;
import modelo.Heroe;
import modelo.JuegoModelo;
import modelo.ResultadoPoder;
import modelo.Tablero;
import patrones.command.ActivarPoderCommand;
import patrones.command.GestorComandos;
import patrones.observer.EventoJuego;
import patrones.observer.IObserver;
import patrones.observer.TipoEventoJuego;
import persistencia.IPersistenciaDAO;
import persistencia.PartidaDTO;

public class VentanaJuego extends JFrame implements IObserver {

    private final String jugador;
    private final JuegoModelo modelo;
    private final JuegoController controller;
    private final GestorComandos gestorCmd;
    private final IPersistenciaDAO dao;

    private final int filas;
    private final int columnas;
    private boolean modoPoder;
    private boolean oscuro;
    private int congeladoSegundos;
    private Celda celdaDetonada;

    private final JLabel etiquetaJugador;
    private final JLabel etiquetaMinas;
    private final JLabel etiquetaHeroe;
    private final JLabel etiquetaEnergia;
    private final JLabel etiquetaTiempo;

    private final JButton botonReiniciar;
    private final JButton botonPoder;
    private final JButton botonDeshacer;
    private final JButton botonRehacer;
    private final JButton botonTema;

    private final JButton[][] botones;
    private final JPanel panelTablero;
    private final JPanel panelSuperior;
    private final JPanel panelInferior;
    private final Timer temporizador;

    private final ImageIcon iconoBandera;
    private final ImageIcon iconoDuda;
    private final ImageIcon iconoMina;
    private final ImageIcon iconoDesactivada;
    private final ImageIcon iconoExplosion;
    private final ImageIcon iconoEscudo;
    private final ImageIcon iconoHeroe;

    public VentanaJuego(String jugador, JuegoModelo modelo, JuegoController controller, GestorComandos gestorCmd, IPersistenciaDAO dao, boolean oscuro) {
        super("buscaminas heroes");
        this.jugador = jugador;
        this.modelo = modelo;
        this.controller = controller;
        this.gestorCmd = gestorCmd;
        this.dao = dao;
        this.filas = modelo.getTablero().getFilas();
        this.columnas = modelo.getTablero().getColumnas();
        this.modoPoder = false;
        this.oscuro = oscuro;
        this.congeladoSegundos = 0;
        this.celdaDetonada = null;

        setLayout(new BorderLayout(10, 10));

        int tamBoton = (columnas > 16) ? 38 : (filas > 8 ? 42 : 50);
        int tamIcono = tamBoton - 6;

        iconoBandera = cargarIcono("bandera.png", tamIcono, tamIcono);
        iconoDuda = cargarIcono("duda.png", tamIcono, tamIcono);
        iconoMina = cargarIcono("mina.png", tamIcono, tamIcono);
        iconoDesactivada = cargarIcono("mina_desactivada.png", tamIcono, tamIcono);
        iconoExplosion = cargarIcono("explosion.png", tamIcono, tamIcono);
        iconoEscudo = cargarIcono("escudo.png", 28, 28);
        iconoHeroe = cargarIcono(obtenerArchivoHeroe(), 34, 34);

        panelSuperior = new JPanel(new GridLayout(2, 3, 10, 5));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(8, 14, 5, 14));

        etiquetaJugador = new JLabel("jugador " + jugador, SwingConstants.LEFT);
        etiquetaJugador.setFont(new Font("SansSerif", Font.PLAIN, 13));

        botonReiniciar = new JButton("reiniciar");
        botonReiniciar.setFont(new Font("SansSerif", Font.PLAIN, 12));

        etiquetaMinas = new JLabel("minas " + modelo.getMinasRestantes(), SwingConstants.RIGHT);
        etiquetaMinas.setFont(new Font("SansSerif", Font.PLAIN, 13));

        etiquetaHeroe = new JLabel(modelo.getHeroe().getNombre(), iconoHeroe, SwingConstants.LEFT);
        etiquetaHeroe.setFont(new Font("SansSerif", Font.PLAIN, 12));

        etiquetaEnergia = new JLabel("energia " + modelo.getHeroe().getEnergiaActual(), SwingConstants.CENTER);
        etiquetaEnergia.setFont(new Font("SansSerif", Font.PLAIN, 12));
        actualizarIconoEscudo();

        etiquetaTiempo = new JLabel("tiempo 0 s", SwingConstants.RIGHT);
        etiquetaTiempo.setFont(new Font("SansSerif", Font.PLAIN, 12));

        panelSuperior.add(etiquetaJugador);
        panelSuperior.add(botonReiniciar);
        panelSuperior.add(etiquetaMinas);
        panelSuperior.add(etiquetaHeroe);
        panelSuperior.add(etiquetaEnergia);
        panelSuperior.add(etiquetaTiempo);
        add(panelSuperior, BorderLayout.NORTH);

        panelTablero = new JPanel(new GridLayout(filas, columnas, 2, 2));
        panelTablero.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        botones = new JButton[filas][columnas];

        ManejadorCasilla manejador = new ManejadorCasilla();

        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(tamBoton, tamBoton));
                b.setMargin(new Insets(0, 0, 0, 0));
                b.setFont(new Font("SansSerif", Font.BOLD, columnas > 16 ? 18 : 20));
                b.setFocusPainted(false);
                b.setOpaque(true);
                b.addMouseListener(manejador);

                botones[i][j] = b;
                panelTablero.add(b);
            }
        }
        add(panelTablero, BorderLayout.CENTER);

        panelInferior = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        botonPoder = new JButton("usar poder");
        botonDeshacer = new JButton("deshacer");
        botonRehacer = new JButton("rehacer");
        botonTema = new JButton("tema oscuro");

        panelInferior.add(botonPoder);
        panelInferior.add(botonDeshacer);
        panelInferior.add(botonRehacer);
        panelInferior.add(botonTema);
        add(panelInferior, BorderLayout.SOUTH);

        this.modelo.registrarObservador(this);
        refrescarVista();

        ManejadorBotones manejadorBotones = new ManejadorBotones();
        botonReiniciar.addActionListener(manejadorBotones);
        botonPoder.addActionListener(manejadorBotones);
        botonDeshacer.addActionListener(manejadorBotones);
        botonRehacer.addActionListener(manejadorBotones);
        botonTema.addActionListener(manejadorBotones);

        temporizador = new Timer(1000, manejadorBotones);
        temporizador.start();

        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void actualizarIconoEscudo() {
        if (modelo.getHeroe().isEscudoActivo()) {
            etiquetaEnergia.setIcon(iconoEscudo);
        } else {
            etiquetaEnergia.setIcon(null);
        }
    }

    private void aplicarTema() {
        Color fondo;
        Color celdaTapada;
        Color celdaAbierta;
        Color borde;
        Color texto;

        if (oscuro) {
            fondo = new Color(35, 39, 46);
            celdaTapada = new Color(72, 79, 94);
            celdaAbierta = new Color(45, 50, 60);
            borde = new Color(95, 104, 122);
            texto = Color.WHITE;

            etiquetaMinas.setForeground(new Color(255, 110, 110));
            etiquetaEnergia.setForeground(new Color(100, 220, 120));
            botonTema.setText("tema claro");
        } else {
            fondo = new Color(240, 240, 240);
            celdaTapada = new Color(210, 214, 220);
            celdaAbierta = new Color(242, 244, 247);
            borde = new Color(165, 170, 180);
            texto = Color.BLACK;

            etiquetaMinas.setForeground(Color.RED);
            etiquetaEnergia.setForeground(new Color(0, 128, 0));
            botonTema.setText("tema oscuro");
        }

        getContentPane().setBackground(fondo);
        panelSuperior.setBackground(fondo);
        panelTablero.setBackground(fondo);
        panelInferior.setBackground(fondo);

        etiquetaJugador.setForeground(texto);
        etiquetaHeroe.setForeground(texto);
        etiquetaTiempo.setForeground(texto);

        Tablero tablero = modelo.getTablero();
        EstadoJuego estado = modelo.getEstado();

        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                Celda celda = tablero.getCelda(i, j);
                JButton b = botones[i][j];
                b.setOpaque(true);
                b.setBorder(BorderFactory.createLineBorder(borde, 1));

                if (celda == celdaDetonada && estado == EstadoJuego.DERROTA) {
                    b.setBackground(new Color(220, 80, 80));
                } else if (celda.estaRevelada() || (estado == EstadoJuego.DERROTA && celda.esMina())) {
                    b.setBackground(celdaAbierta);
                } else {
                    b.setBackground(celdaTapada);
                    b.setForeground(texto);
                }
            }
        }
    }

    private void refrescarVista() {
        Tablero tablero = modelo.getTablero();
        EstadoJuego estado = modelo.getEstado();

        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                Celda celda = tablero.getCelda(i, j);
                JButton boton = botones[i][j];

                if (celda.estaRevelada()) {
                    if (celda.estaDesactivada()) {
                        boton.setIcon(iconoDesactivada);
                        boton.setText("");
                    } else if (celda.esMina()) {
                        boton.setIcon(celda == celdaDetonada ? iconoExplosion : iconoMina);
                        boton.setText("");
                    } else {
                        boton.setIcon(null);
                        int cerca = celda.getMinasAdyacentes();
                        if (cerca > 0) {
                            boton.setText(String.valueOf(cerca));
                            boton.setForeground(obtenerColorNumero(cerca));
                        } else {
                            boton.setText("");
                        }
                    }
                } else if (estado == EstadoJuego.DERROTA && celda.esMina()) {
                    boton.setIcon(iconoMina);
                    boton.setText("");
                } else {
                    boton.setText("");
                    if (celda.tieneBandera()) {
                        boton.setIcon(iconoBandera);
                    } else if (celda.tieneInterrogacion()) {
                        boton.setIcon(iconoDuda);
                    } else if (celda.estaDesactivada()) {
                        boton.setIcon(iconoDesactivada);
                    } else {
                        boton.setIcon(null);
                    }
                }
            }
        }

        etiquetaMinas.setText("minas " + modelo.getMinasRestantes());
        etiquetaEnergia.setText("energia " + modelo.getHeroe().getEnergiaActual());
        actualizarIconoEscudo();
        aplicarTema();
    }

    private Color obtenerColorNumero(int numero) {
        if (oscuro) {
            if (numero == 1) {
                return new Color(100, 180, 255);
            } else if (numero == 2) {
                return new Color(110, 235, 110);
            } else if (numero == 3) {
                return new Color(255, 110, 110);
            } else if (numero == 4) {
                return new Color(185, 145, 255);
            } else if (numero == 5) {
                return new Color(255, 175, 85);
            } else if (numero == 6) {
                return Color.CYAN;
            } else {
                return Color.WHITE;
            }
        } else {
            if (numero == 1) {
                return new Color(0, 80, 220);
            } else if (numero == 2) {
                return new Color(0, 140, 0);
            } else if (numero == 3) {
                return Color.RED;
            } else if (numero == 4) {
                return new Color(0, 0, 130);
            } else if (numero == 5) {
                return new Color(140, 0, 0);
            } else if (numero == 6) {
                return new Color(0, 140, 140);
            } else {
                return Color.BLACK;
            }
        }
    }

    @Override
    public void actualizar(EventoJuego evento) {
        TipoEventoJuego tipo = evento.getTipo();

        if (tipo == TipoEventoJuego.PARTIDA_PERDIDA && evento.getDatos() instanceof Celda) {
            celdaDetonada = (Celda) evento.getDatos();
        } else if (tipo == TipoEventoJuego.PARTIDA_REINICIADA) {
            celdaDetonada = null;
            congeladoSegundos = 0;
            modoPoder = false;
            botonPoder.setText("usar poder");
            etiquetaTiempo.setText("tiempo 0 s");
        } else if (tipo == TipoEventoJuego.TIEMPO_ACTUALIZADO) {
            etiquetaTiempo.setText("tiempo " + modelo.getTiempoSegundos() + " s");
            return;
        }

        refrescarVista();

        if (tipo == TipoEventoJuego.PODER_ACTIVADO && evento.getDatos() instanceof ResultadoPoder) {
            ResultadoPoder res = (ResultadoPoder) evento.getDatos();
            if (res.getSegundosCongelados() > 0) {
                congeladoSegundos += res.getSegundosCongelados();
            }
            JOptionPane.showMessageDialog(this, res.getMensaje(), "poder activado", JOptionPane.INFORMATION_MESSAGE);
        } else if (tipo == TipoEventoJuego.PARTIDA_GANADA) {
            guardarResultado("VICTORIA");
            JOptionPane.showMessageDialog(this, evento.getMensaje(), "victoria", JOptionPane.INFORMATION_MESSAGE);
        } else if (tipo == TipoEventoJuego.PARTIDA_PERDIDA) {
            guardarResultado("DERROTA");
            JOptionPane.showMessageDialog(this, evento.getMensaje(), "derrota", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardarResultado(String resultado) {
        GestorLog.registrar("juego", jugador + " termino partida: " + resultado + " en " + modelo.getTiempoSegundos() + " s");
        if (dao != null) {
            try {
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
            } catch (PersistenciaException ex) {
                GestorLog.registrar("error", "no se pudo guardar en sqlite: " + ex.getMessage());
            }
        }
    }

    private ImageIcon cargarIcono(String nombreArchivo, int ancho, int alto) {
        java.net.URL url = getClass().getResource("/Vista/imagenes/" + nombreArchivo);
        if (url == null) {
            return null;
        }
        ImageIcon original = new ImageIcon(url);
        Image img = original.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    private String obtenerArchivoHeroe() {
        String nombreHeroe = modelo.getHeroe().getNombre();
        if (nombreHeroe.equals("Zapador")) {
            return "zapador.png";
        } else if (nombreHeroe.equals("Ingeniero")) {
            return "ingeniero.png";
        } else if (nombreHeroe.equals("Crono-Agente")) {
            return "mago.png";
        } else {
            return "explorador.png";
        }
    }

    private class ManejadorBotones implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == temporizador) {
                if (modelo.getEstado() == EstadoJuego.EN_PROGRESO) {
                    if (congeladoSegundos > 0) {
                        congeladoSegundos--;
                        etiquetaTiempo.setText("congelado " + congeladoSegundos + " s");
                    } else {
                        modelo.incrementarTiempo();
                    }
                }
            } else if (e.getSource() == botonTema) {
                oscuro = !oscuro;
                refrescarVista();
            } else if (e.getSource() == botonReiniciar) {
                gestorCmd.limpiar();
                modelo.reiniciarPartida();
                GestorLog.registrar("juego", jugador + " reinicio la partida");
            } else if (e.getSource() == botonPoder) {
                if (!modelo.getHeroe().tieneEnergiaSuficiente()) {
                    JOptionPane.showMessageDialog(VentanaJuego.this, "no tienes energia suficiente", "sin energia", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                modoPoder = !modoPoder;
                if (modoPoder) {
                    botonPoder.setText("elige casilla");
                } else {
                    botonPoder.setText("usar poder");
                }
            } else if (e.getSource() == botonDeshacer) {
                try {
                    controller.onDeshacer();
                    GestorLog.registrar("juego", jugador + " deshizo jugada");
                } catch (BuscaminasException ex) {
                    JOptionPane.showMessageDialog(VentanaJuego.this, ex.getMessage(), "aviso", JOptionPane.WARNING_MESSAGE);
                }
            } else if (e.getSource() == botonRehacer) {
                try {
                    controller.onRehacer();
                    GestorLog.registrar("juego", jugador + " rehizo jugada");
                } catch (BuscaminasException ex) {
                    JOptionPane.showMessageDialog(VentanaJuego.this, ex.getMessage(), "aviso", JOptionPane.WARNING_MESSAGE);
                }
            }
        }
    }

    private class ManejadorCasilla extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            JButton boton = (JButton) e.getSource();

            int f = -1;
            int c = -1;

            for (int i = 0; i < filas; i++) {
                for (int j = 0; j < columnas; j++) {
                    if (botones[i][j] == boton) {
                        f = i;
                        c = j;
                        break;
                    }
                }
            }

            try {
                if (SwingUtilities.isRightMouseButton(e) || e.isMetaDown()) {
                    controller.onBanderaClick(f, c);
                    GestorLog.registrar("juego", jugador + " cambio marca en " + f + " " + c);
                } else if (modoPoder) {
                    modoPoder = false;
                    botonPoder.setText("usar poder");
                    gestorCmd.ejecutarComando(new ActivarPoderCommand(modelo, f, c));
                    GestorLog.registrar("juego", jugador + " uso poder en " + f + " " + c);
                } else {
                    if (!modelo.getTablero().getCelda(f, c).estaRevelada()) {
                        controller.onCeldaClick(f, c);
                        GestorLog.registrar("juego", jugador + " abrio casilla en " + f + " " + c);
                    }
                }
            } catch (BuscaminasException ex) {
                JOptionPane.showMessageDialog(VentanaJuego.this, ex.getMessage(), "aviso", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}