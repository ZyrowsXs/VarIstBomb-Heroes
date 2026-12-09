package vista;

import modelo.Celda;
import modelo.ResultadoPoder;
import modelo.Tablero;
import patrones.observer.EventoJuego;
import patrones.observer.IObserver;
import patrones.observer.TipoEventoJuego;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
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
    private int tamIcono = 26;
    private boolean modoPoderActivo;
    private Tablero tableroActual;
    private boolean derrota = false;
    private Celda celdaDetonada = null;
    private BiConsumer<Integer, Integer> onClicIzquierdo;
    private BiConsumer<Integer, Integer> onClicDerecho;

    public TableroPanel() {
        aplicarTema();
    }

    public void setListeners(BiConsumer<Integer, Integer> izq, BiConsumer<Integer, Integer> der) {
        this.onClicIzquierdo = izq;
        this.onClicDerecho = der;
    }

    public void setModoPoderActivo(boolean activo) {
        this.modoPoderActivo = activo;
        setCursor(Cursor.getPredefinedCursor(activo ? Cursor.CROSSHAIR_CURSOR : Cursor.DEFAULT_CURSOR));
        actualizarBorde();
    }

    public void aplicarTema() {
        setBackground(GestorTema.fondo());
        actualizarBorde();
        refrescarTablero();
    }

    private void actualizarBorde() {
        Border borde = modoPoderActivo
            ? BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GestorTema.BORDE_PODER, 2),
                BorderFactory.createEmptyBorder(6, 6, 6, 6))
            : BorderFactory.createEmptyBorder(8, 8, 8, 8);
        setBorder(borde);
    }

    public void construirGrid(Tablero tablero) {
        this.tableroActual = tablero;
        this.derrota = false;
        this.celdaDetonada = null;
        this.filas = tablero.getFilas();
        this.columnas = tablero.getColumnas();
        int tamCelda = (columnas > 16) ? 28 : (filas > 8 || columnas > 8 ? 34 : 44);
        this.tamIcono = tamCelda - 8;
        Font fuenteCelda = GestorTema.fuente(Font.BOLD, tamCelda <= 30 ? 12 : 14);

        removeAll();
        setLayout(new GridLayout(filas, columnas, 2, 2));
        botones = new JButton[filas][columnas];

        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(tamCelda, tamCelda));
                btn.setMargin(new Insets(0, 0, 0, 0));
                btn.setOpaque(true);
                btn.setFocusPainted(false);
                btn.setBorder(BorderFactory.createLineBorder(GestorTema.borde(), 1));
                btn.setFont(fuenteCelda);
                btn.setBackground(GestorTema.celdaOculta());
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

                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (!derrota && tableroActual != null && !tableroActual.getCelda(fila, col).estaRevelada()) {
                            btn.setBackground(GestorTema.celdaHover());
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (!derrota && tableroActual != null && !tableroActual.getCelda(fila, col).estaRevelada()) {
                            btn.setBackground(GestorTema.celdaOculta());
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
        Border bordeCelda = BorderFactory.createLineBorder(GestorTema.borde(), 1);
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                Celda celda = tableroActual.getCelda(f, c);
                JButton btn = botones[f][c];
                btn.setBorder(bordeCelda);
                if (celda.estaRevelada()) {
                    if (celda.esMina()) {
                        btn.setBackground(GestorTema.MINA_DETONADA);
                        aplicarIconoOFallback(btn, GestorRecursos.EXPLOSION, "*", Color.WHITE);
                    } else {
                        btn.setBackground(GestorTema.celdaRevelada());
                        int ady = celda.getMinasAdyacentes();
                        if (celda.estaDesactivada() && ady == 0) {
                            aplicarIconoOFallback(btn, GestorRecursos.MINA_DESACTIVADA, "D", GestorTema.textoSecundario());
                        } else if (ady > 0) {
                            btn.setIcon(null);
                            btn.setText(String.valueOf(ady));
                            btn.setForeground(GestorTema.colorNumero(ady));
                        } else {
                            btn.setIcon(null);
                            btn.setText("");
                        }
                    }
                } else if (derrota && celda.esMina()) {
                    if (celda == celdaDetonada) {
                        btn.setBackground(GestorTema.MINA_DETONADA);
                        aplicarIconoOFallback(btn, GestorRecursos.EXPLOSION, "*", Color.WHITE);
                    } else {
                        btn.setBackground(GestorTema.celdaRevelada());
                        aplicarIconoOFallback(btn, GestorRecursos.MINA, "*", GestorTema.minasTexto());
                    }
                } else {
                    btn.setBackground(GestorTema.celdaOculta());
                    if (celda.tieneBandera()) {
                        aplicarIconoOFallback(btn, GestorRecursos.BANDERA, "P", new Color(220, 38, 38));
                    } else if (celda.tieneInterrogacion()) {
                        aplicarIconoOFallback(btn, GestorRecursos.DUDA, "?", new Color(37, 99, 235));
                    } else {
                        btn.setIcon(null);
                        btn.setText("");
                    }
                }
            }
        }
    }

    private void aplicarIconoOFallback(JButton btn, String recurso, String fallback, Color colorFallback) {
        ImageIcon icono = GestorRecursos.getIcono(recurso, tamIcono);
        if (icono != null) {
            btn.setIcon(icono);
            btn.setText("");
        } else {
            btn.setIcon(null);
            btn.setText(fallback);
            btn.setForeground(colorFallback);
        }
    }

    private void iluminarSonar(List<Celda> celdas) {
        for (Celda c : celdas) {
            if (!c.estaRevelada()) {
                botones[c.getFila()][c.getColumna()].setBackground(GestorTema.SONAR);
            }
        }
        Timer t = new Timer(2500, e -> refrescarTablero());
        t.setRepeats(false);
        t.start();
    }

    @Override
    public void actualizar(EventoJuego evento) {
        SwingUtilities.invokeLater(() -> {
            if (evento.getTipo() == TipoEventoJuego.PARTIDA_REINICIADA && evento.getDatos() instanceof Tablero t) {
                derrota = false;
                celdaDetonada = null;
                construirGrid(t);
            } else if (evento.getTipo() == TipoEventoJuego.DESHACER_REALIZADO) {
                derrota = false;
                celdaDetonada = null;
                refrescarTablero();
            } else if (evento.getTipo() == TipoEventoJuego.PARTIDA_PERDIDA) {
                derrota = true;
                celdaDetonada = (evento.getDatos() instanceof Celda c) ? c : null;
                refrescarTablero();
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
