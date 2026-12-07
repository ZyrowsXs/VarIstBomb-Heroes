package Vista;

import Permanencia.GestorLog;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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

public class VentanaJuego extends JFrame {

    private String jugador;
    private String heroe;
    private int filas;
    private int columnas;
    private int totalMinas;
    private int minasRestantes;
    private int energia;
    private int segundos;
    private boolean modoPoder;
    private boolean oscuro;

    private int ultimaFila;
    private int ultimaCol;
    private boolean puedeDeshacer;
    private boolean puedeRehacer;

    private JLabel etiquetaJugador;
    private JLabel etiquetaMinas;
    private JLabel etiquetaHeroe;
    private JLabel etiquetaEnergia;
    private JLabel etiquetaTiempo;

    private JButton botonReiniciar;
    private JButton botonPoder;
    private JButton botonDeshacer;
    private JButton botonRehacer;
    private JButton botonTema;

    private JButton[][] botones;
    private JPanel panelTablero;
    private JPanel panelSuperior;
    private JPanel panelInferior;
    private Timer temporizador;

    private ImageIcon iconoBandera;
    private ImageIcon iconoDuda;
    private ImageIcon iconoMina;
    private ImageIcon iconoDesactivada;
    private ImageIcon iconoExplosion;
    private ImageIcon iconoEscudo;
    private ImageIcon iconoHeroe;

    public VentanaJuego(String jugador, String heroe, int filas, int columnas, int totalMinas, boolean oscuro) {
        super("buscaminas heroes");
        this.jugador = jugador;
        this.heroe = heroe;
        this.filas = filas;
        this.columnas = columnas;
        this.totalMinas = totalMinas;
        this.minasRestantes = totalMinas;
        this.energia = 100;
        this.segundos = 0;
        this.modoPoder = false;
        this.oscuro = oscuro;
        this.ultimaFila = -1;
        this.ultimaCol = -1;
        this.puedeDeshacer = false;
        this.puedeRehacer = false;

        setLayout(new BorderLayout(10, 10));

        iconoBandera = cargarIcono("bandera.png", 26, 26);
        iconoDuda = cargarIcono("duda.png", 26, 26);
        iconoMina = cargarIcono("mina.png", 26, 26);
        iconoDesactivada = cargarIcono("mina_desactivada.png", 26, 26);
        iconoExplosion = cargarIcono("explosion.png", 26, 26);
        iconoEscudo = cargarIcono("escudo.png", 24, 24);
        iconoHeroe = cargarIcono(obtenerArchivoHeroe(), 28, 28);

        panelSuperior = new JPanel(new GridLayout(2, 3, 10, 5));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(8, 14, 5, 14));

        etiquetaJugador = new JLabel("jugador " + jugador, SwingConstants.LEFT);
        etiquetaJugador.setFont(new Font("SansSerif", Font.PLAIN, 13));

        botonReiniciar = new JButton("reiniciar");
        botonReiniciar.setFont(new Font("SansSerif", Font.PLAIN, 12));

        etiquetaMinas = new JLabel("minas " + minasRestantes, SwingConstants.RIGHT);
        etiquetaMinas.setFont(new Font("SansSerif", Font.PLAIN, 13));

        etiquetaHeroe = new JLabel(heroe, iconoHeroe, SwingConstants.LEFT);
        etiquetaHeroe.setFont(new Font("SansSerif", Font.PLAIN, 12));

        etiquetaEnergia = new JLabel("energia " + energia, SwingConstants.CENTER);
        etiquetaEnergia.setFont(new Font("SansSerif", Font.PLAIN, 12));
        if (heroe.equals("Zapador")) {
            etiquetaEnergia.setIcon(iconoEscudo);
        }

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
                b.setPreferredSize(new Dimension(52, 46));
                b.setFont(new Font("SansSerif", Font.BOLD, 12));
                b.setFocusPainted(false);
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

        aplicarTema();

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

    private void aplicarTema() {
        Color fondo;
        Color celdaTapada;
        Color celdaAbierta;
        Color texto;

        if (oscuro) {
            fondo = new Color(35, 39, 46);
            celdaTapada = new Color(60, 66, 78);
            celdaAbierta = Color.GRAY;
            texto = Color.WHITE;

            etiquetaMinas.setForeground(new Color(255, 110, 110));
            etiquetaEnergia.setForeground(new Color(100, 220, 120));
            botonTema.setText("tema claro");
        } else {
            fondo = new Color(240, 240, 240);
            celdaTapada = null;
            celdaAbierta = Color.LIGHT_GRAY;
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

        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                if (botones[i][j].isEnabled()) {
                    botones[i][j].setBackground(celdaTapada);
                    botones[i][j].setForeground(texto);
                    botones[i][j].setOpaque(oscuro);
                    botones[i][j].setBorderPainted(!oscuro);
                } else {
                    botones[i][j].setBackground(celdaAbierta);
                    botones[i][j].setOpaque(true);
                    botones[i][j].setBorderPainted(!oscuro);
                }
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
        if (heroe.equals("Zapador")) {
            return "zapador.png";
        } else if (heroe.equals("Ingeniero")) {
            return "ingeniero.png";
        } else if (heroe.equals("Crono-Agente")) {
            return "mago.png";
        } else {
            return "explorador.png";
        }
    }

    private class ManejadorBotones implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == temporizador) {
                segundos++;
                etiquetaTiempo.setText("tiempo " + segundos + " s");
            } else if (e.getSource() == botonTema) {
                oscuro = !oscuro;
                aplicarTema();
            } else if (e.getSource() == botonReiniciar) {
                for (int i = 0; i < filas; i++) {
                    for (int j = 0; j < columnas; j++) {
                        botones[i][j].setEnabled(true);
                        botones[i][j].setText("");
                        botones[i][j].setIcon(null);
                    }
                }
                minasRestantes = totalMinas;
                energia = 100;
                segundos = 0;
                modoPoder = false;
                ultimaFila = -1;
                ultimaCol = -1;
                puedeDeshacer = false;
                puedeRehacer = false;

                etiquetaMinas.setText("minas " + minasRestantes);
                etiquetaEnergia.setText("energia " + energia);
                etiquetaTiempo.setText("tiempo 0 s");
                botonPoder.setText("usar poder");
                aplicarTema();
                GestorLog.registrar("juego", jugador + " reinicio la partida");
            } else if (e.getSource() == botonPoder) {
                if (energia < 30) {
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
                if (puedeDeshacer && ultimaFila != -1) {
                    botones[ultimaFila][ultimaCol].setEnabled(true);
                    botones[ultimaFila][ultimaCol].setIcon(null);
                    aplicarTema();
                    puedeDeshacer = false;
                    puedeRehacer = true;
                    GestorLog.registrar("juego", jugador + " deshizo jugada en " + ultimaFila + " " + ultimaCol);
                }
            } else if (e.getSource() == botonRehacer) {
                if (puedeRehacer && ultimaFila != -1) {
                    botones[ultimaFila][ultimaCol].setEnabled(false);
                    botones[ultimaFila][ultimaCol].setIcon(null);
                    botones[ultimaFila][ultimaCol].setOpaque(true);
                    botones[ultimaFila][ultimaCol].setBackground(oscuro ? Color.GRAY : Color.LIGHT_GRAY);
                    puedeRehacer = false;
                    puedeDeshacer = true;
                    GestorLog.registrar("juego", jugador + " rehizo jugada en " + ultimaFila + " " + ultimaCol);
                }
            }
        }
    }

    private class ManejadorCasilla extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            JButton boton = (JButton) e.getSource();
            if (!boton.isEnabled()) {
                return;
            }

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

            if (SwingUtilities.isRightMouseButton(e) || e.isMetaDown()) {
                if (boton.getIcon() == null) {
                    boton.setIcon(iconoBandera);
                    minasRestantes--;
                    etiquetaMinas.setText("minas " + minasRestantes);
                    GestorLog.registrar("juego", jugador + " puso bandera en " + f + " " + c);
                } else if (boton.getIcon() == iconoBandera) {
                    boton.setIcon(iconoDuda);
                    minasRestantes++;
                    etiquetaMinas.setText("minas " + minasRestantes);
                    GestorLog.registrar("juego", jugador + " puso duda en " + f + " " + c);
                } else if (boton.getIcon() == iconoDuda) {
                    boton.setIcon(null);
                }
            } else {
                if (modoPoder) {
                    energia = Math.max(0, energia - 30);
                    etiquetaEnergia.setText("energia " + energia);
                    modoPoder = false;
                    botonPoder.setText("usar poder");
                    boton.setOpaque(true);
                    boton.setBackground(Color.CYAN);
                    if (heroe.equals("Zapador")) {
                        boton.setIcon(iconoDesactivada);
                    }
                    GestorLog.registrar("juego", jugador + " uso poder de " + heroe + " en " + f + " " + c);
                    return;
                }

                if (boton.getIcon() != iconoBandera) {
                    boton.setEnabled(false);
                    boton.setText("");
                    boton.setIcon(null);
                    boton.setOpaque(true);
                    boton.setBackground(oscuro ? Color.GRAY : Color.LIGHT_GRAY);
                    ultimaFila = f;
                    ultimaCol = c;
                    puedeDeshacer = true;
                    puedeRehacer = false;
                    GestorLog.registrar("juego", jugador + " abrio casilla en " + f + " " + c);
                }
            }
        }
    }
}