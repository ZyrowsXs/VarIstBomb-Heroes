package Vista;

import Permanencia.GestorLog;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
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

    private JButton[][] botones;
    private JPanel panelTablero;
    private JPanel panelSuperior;
    private JPanel panelInferior;
    private Timer temporizador;

    public VentanaJuego(String jugador, String heroe, int filas, int columnas, int totalMinas) {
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
        this.ultimaFila = -1;
        this.ultimaCol = -1;
        this.puedeDeshacer = false;
        this.puedeRehacer = false;

        setLayout(new BorderLayout(10, 10));

        panelSuperior = new JPanel(new GridLayout(2, 3, 10, 5));

        etiquetaJugador = new JLabel("jugador " + jugador, SwingConstants.LEFT);
        etiquetaJugador.setFont(new Font("SansSerif", Font.PLAIN, 13));

        botonReiniciar = new JButton("reiniciar");
        botonReiniciar.setFont(new Font("SansSerif", Font.PLAIN, 12));

        etiquetaMinas = new JLabel("minas " + minasRestantes, SwingConstants.RIGHT);
        etiquetaMinas.setFont(new Font("SansSerif", Font.PLAIN, 13));
        etiquetaMinas.setForeground(Color.RED);

        etiquetaHeroe = new JLabel("heroe " + heroe, SwingConstants.LEFT);
        etiquetaHeroe.setFont(new Font("SansSerif", Font.PLAIN, 12));

        etiquetaEnergia = new JLabel("energia " + energia, SwingConstants.CENTER);
        etiquetaEnergia.setFont(new Font("SansSerif", Font.PLAIN, 12));
        etiquetaEnergia.setForeground(new Color(0, 128, 0));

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
        botones = new JButton[filas][columnas];

        ManejadorCasilla manejador = new ManejadorCasilla();

        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(40, 40));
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

        panelInferior.add(botonPoder);
        panelInferior.add(botonDeshacer);
        panelInferior.add(botonRehacer);
        add(panelInferior, BorderLayout.SOUTH);

        ManejadorBotones manejadorBotones = new ManejadorBotones();
        botonReiniciar.addActionListener(manejadorBotones);
        botonPoder.addActionListener(manejadorBotones);
        botonDeshacer.addActionListener(manejadorBotones);
        botonRehacer.addActionListener(manejadorBotones);

        temporizador = new Timer(1000, manejadorBotones);
        temporizador.start();

        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private class ManejadorBotones implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == temporizador) {
                segundos++;
                etiquetaTiempo.setText("tiempo " + segundos + " s");
            } else if (e.getSource() == botonReiniciar) {
                for (int i = 0; i < filas; i++) {
                    for (int j = 0; j < columnas; j++) {
                        botones[i][j].setEnabled(true);
                        botones[i][j].setBackground(null);
                        botones[i][j].setText("");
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
                    botones[ultimaFila][ultimaCol].setBackground(null);
                    puedeDeshacer = false;
                    puedeRehacer = true;
                    GestorLog.registrar("juego", jugador + " deshizo jugada en " + ultimaFila + " " + ultimaCol);
                }
            } else if (e.getSource() == botonRehacer) {
                if (puedeRehacer && ultimaFila != -1) {
                    botones[ultimaFila][ultimaCol].setEnabled(false);
                    botones[ultimaFila][ultimaCol].setBackground(Color.LIGHT_GRAY);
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

            if (e.isMetaDown()) {
                if (boton.getText().isEmpty()) {
                    boton.setText("B");
                    minasRestantes--;
                    etiquetaMinas.setText("minas " + minasRestantes);
                    GestorLog.registrar("juego", jugador + " puso bandera en " + f + " " + c);
                } else if (boton.getText().equals("B")) {
                    boton.setText("?");
                    minasRestantes++;
                    etiquetaMinas.setText("minas " + minasRestantes);
                    GestorLog.registrar("juego", jugador + " puso duda en " + f + " " + c);
                } else if (boton.getText().equals("?")) {
                    boton.setText("");
                }
            } else {
                if (modoPoder) {
                    energia = Math.max(0, energia - 30);
                    etiquetaEnergia.setText("energia " + energia);
                    modoPoder = false;
                    botonPoder.setText("usar poder");
                    boton.setBackground(Color.CYAN);
                    GestorLog.registrar("juego", jugador + " uso poder de " + heroe + " en " + f + " " + c);
                    return;
                }

                if (!boton.getText().equals("B")) {
                    boton.setEnabled(false);
                    boton.setBackground(Color.LIGHT_GRAY);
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