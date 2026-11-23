package Vista;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Font;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import Permanencia.GestorLog;

public class VentanaJuego extends JFrame {

    private String jugador;
    private int filas;
    private int columnas;
    private int totalMinas;

    private JLabel etiquetaJugador;
    private JLabel etiquetaMinas;
    private JButton botonReiniciar;

    private JButton[][] botones;
    private JPanel panelTablero;
    private JPanel panelSuperior;

    public VentanaJuego(String jugador, int filas, int columnas, int totalMinas) {
        super("buscaminas heroes");
        this.jugador = jugador;
        this.filas = filas;
        this.columnas = columnas;
        this.totalMinas = totalMinas;

        setLayout(new BorderLayout(10, 10));

        panelSuperior = new JPanel(new GridLayout(1, 3, 10, 10));
        
        etiquetaJugador = new JLabel("jugador: " + jugador, SwingConstants.LEFT);
        etiquetaJugador.setFont(new Font("SansSerif", Font.PLAIN, 13));

        botonReiniciar = new JButton("reiniciar");
        botonReiniciar.setFont(new Font("SansSerif", Font.PLAIN, 12));

        etiquetaMinas = new JLabel("minas: " + totalMinas, SwingConstants.RIGHT);
        etiquetaMinas.setFont(new Font("SansSerif", Font.PLAIN, 13));
        etiquetaMinas.setForeground(Color.RED);

        panelSuperior.add(etiquetaJugador);
        panelSuperior.add(botonReiniciar);
        panelSuperior.add(etiquetaMinas);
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

        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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

            if (e.isMetaDown()) {
                if (boton.getText().equals("B")) {
                    boton.setText("");
                } else if (boton.getText().isEmpty()) {
                    boton.setText("B");
                    GestorLog.registrar("juego", jugador + " puso bandera en " + f + " " + c);
                }
            } else {
                if (!boton.getText().equals("B")) {
                    boton.setEnabled(false);
                    boton.setBackground(Color.LIGHT_GRAY);
                    GestorLog.registrar("juego", jugador + " abrio casilla en " + f + " " + c);
                }
            }
        }
    }
}