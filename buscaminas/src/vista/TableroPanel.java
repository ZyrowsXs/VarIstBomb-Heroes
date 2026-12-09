package vista;

import modelo.Celda;
import modelo.ResultadoPoder;
import modelo.Tablero;
import patrones.observer.EventoJuego;
import patrones.observer.IObserver;
import patrones.observer.TipoEventoJuego;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.BiConsumer;

public class TableroPanel extends JPanel implements IObserver {
    private JButton[][] botones;
    private int filas;
    private int columnas;
    private Tablero tableroActual;
    private BiConsumer<Integer, Integer> onClicIzquierdo;
    private BiConsumer<Integer, Integer> onClicDerecho;

    public TableroPanel() {
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setBackground(new Color(226, 232, 240));
    }

    public void setListeners(BiConsumer<Integer, Integer> izq, BiConsumer<Integer, Integer> der) {
        this.onClicIzquierdo = izq;
        this.onClicDerecho = der;
    }

    public void construirGrid(Tablero tablero) {
        this.tableroActual = tablero;
        this.filas = tablero.getFilas();
        this.columnas = tablero.getColumnas();
        removeAll();
        setLayout(new GridLayout(filas, columnas, 2, 2));
        botones = new JButton[filas][columnas];

        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(32, 32));
                btn.setMargin(new Insets(0, 0, 0, 0));
                btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
                btn.setFocusPainted(false);
                btn.setBackground(new Color(203, 213, 225));
                final int fila = f;
                final int col = c;

                btn.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (SwingUtilities.isLeftMouseButton(e) && onClicIzquierdo != null) {
                            onClicIzquierdo.accept(fila, col);
                        } else if (SwingUtilities.isRightMouseButton(e) && onClicDerecho != null) {
                            onClicDerecho.accept(fila, col);
                        }
                    }
                });
                botones[f][c] = btn;
                add(btn);
            }
        }
        revalidate();
        repaint();
    }

    public void refrescarTablero() {
        if (tableroActual == null || botones == null) return;
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                Celda celda = tableroActual.getCelda(f, c);
                JButton btn = botones[f][c];
                if (celda.estaRevelada()) {
                    btn.setBackground(Color.WHITE);
                    if (celda.esMina()) {
                        btn.setText("*");
                        btn.setBackground(new Color(254, 202, 202));
                        btn.setForeground(Color.RED);
                    } else if (celda.getMinasAdyacentes() > 0) {
                        btn.setText(String.valueOf(celda.getMinasAdyacentes()));
                        btn.setForeground(colorNumero(celda.getMinasAdyacentes()));
                    } else {
                        btn.setText("");
                    }
                } else {
                    btn.setBackground(new Color(203, 213, 225));
                    if (celda.tieneBandera()) {
                        btn.setText("P");
                        btn.setForeground(new Color(220, 38, 38));
                    } else if (celda.tieneInterrogacion()) {
                        btn.setText("?");
                        btn.setForeground(new Color(37, 99, 235));
                    } else {
                        btn.setText("");
                    }
                }
            }
        }
    }

    private void iluminarSonar(List<Celda> celdas) {
        for (Celda c : celdas) {
            if (!c.estaRevelada()) {
                botones[c.getFila()][c.getColumna()].setBackground(new Color(254, 240, 138));
            }
        }
        Timer t = new Timer(2500, e -> refrescarTablero());
        t.setRepeats(false);
        t.start();
    }

    private Color colorNumero(int n) {
        return switch (n) {
            case 1 -> new Color(37, 99, 235);
            case 2 -> new Color(22, 163, 74);
            case 3 -> new Color(220, 38, 38);
            case 4 -> new Color(88, 28, 135);
            default -> Color.DARK_GRAY;
        };
    }

    @Override
    public void actualizar(EventoJuego evento) {
        SwingUtilities.invokeLater(() -> {
            if (evento.getTipo() == TipoEventoJuego.PARTIDA_REINICIADA && evento.getDatos() instanceof Tablero t) {
                construirGrid(t);
            } else if (evento.getTipo() == TipoEventoJuego.PODER_ACTIVADO && evento.getDatos() instanceof ResultadoPoder rp) {
                refrescarTablero();
                if (rp.isEsEscaneoVisual()) {
                    iluminarSonar(rp.getCeldasAfectadas());
                }
            } else {
                refrescarTablero();
            }
        });
    }
}
