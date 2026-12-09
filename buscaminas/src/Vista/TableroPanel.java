package Vista;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.BiConsumer;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import modelo.Celda;
import modelo.EstadoJuego;
import modelo.ResultadoPoder;
import modelo.Tablero;
import patrones.observer.EventoJuego;
import patrones.observer.IObserver;
import patrones.observer.TipoEventoJuego;

public class TableroPanel extends JPanel implements IObserver {
    private JButton[][] botones;
    private int filas;
    private int columnas;
    private Tablero tableroActual;
    private Celda celdaDetonada;
    private boolean derrota;
    private boolean oscuro;

    private ImageIcon iconoBandera;
    private ImageIcon iconoDuda;
    private ImageIcon iconoMina;
    private ImageIcon iconoDesactivada;
    private ImageIcon iconoExplosion;

    private BiConsumer<Integer, Integer> onClicIzquierdo;
    private BiConsumer<Integer, Integer> onClicDerecho;

    public TableroPanel() {
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        this.oscuro = false;
        this.derrota = false;
        setBackground(GestorTema.getFondo(oscuro));
    }

    public void setListeners(BiConsumer<Integer, Integer> izq, BiConsumer<Integer, Integer> der) {
        this.onClicIzquierdo = izq;
        this.onClicDerecho = der;
    }

    public void aplicarTema(boolean oscuro) {
        this.oscuro = oscuro;
        setBackground(GestorTema.getFondo(oscuro));
        refrescarTablero();
    }

    public void construirGrid(Tablero tablero) {
        this.tableroActual = tablero;
        this.filas = tablero.getFilas();
        this.columnas = tablero.getColumnas();
        this.celdaDetonada = null;
        this.derrota = false;

        int tamBoton = (columnas > 16) ? 36 : (filas > 8 ? 38 : 46);
        int tamIcono = tamBoton - 6;

        iconoBandera = GestorRecursos.cargarIcono("bandera.png", tamIcono, tamIcono);
        iconoDuda = GestorRecursos.cargarIcono("duda.png", tamIcono, tamIcono);
        iconoMina = GestorRecursos.cargarIcono("mina.png", tamIcono, tamIcono);
        iconoDesactivada = GestorRecursos.cargarIcono("mina_desactivada.png", tamIcono, tamIcono);
        iconoExplosion = GestorRecursos.cargarIcono("explosion.png", tamIcono, tamIcono);

        removeAll();
        setLayout(new GridLayout(filas, columnas, 2, 2));
        botones = new JButton[filas][columnas];
        Font fuenteCelda = new Font("SansSerif", Font.BOLD, columnas > 16 ? 16 : 18);

        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(tamBoton, tamBoton));
                btn.setMargin(new Insets(0, 0, 0, 0));
                btn.setFont(fuenteCelda);
                btn.setFocusPainted(false);
                btn.setOpaque(true);

                final int fila = f;
                final int col = c;

                btn.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if ((SwingUtilities.isRightMouseButton(e) || e.isMetaDown()) && onClicDerecho != null) {
                            onClicDerecho.accept(fila, col);
                        } else if (SwingUtilities.isLeftMouseButton(e) && onClicIzquierdo != null) {
                            onClicIzquierdo.accept(fila, col);
                        }
                    }
                });

                botones[f][c] = btn;
                add(btn);
            }
        }

        refrescarTablero();
        revalidate();
        repaint();
    }

    public void refrescarTablero() {
        if (tableroActual == null || botones == null) {
            return;
        }
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                Celda celda = tableroActual.getCelda(f, c);
                JButton btn = botones[f][c];
                btn.setOpaque(true);
                btn.setBorder(GestorTema.getBordeCelda(oscuro));

                if (celda.estaRevelada()) {
                    if (celda == celdaDetonada && derrota) {
                        btn.setBackground(GestorTema.getMinaDetonada());
                    } else {
                        btn.setBackground(GestorTema.getCeldaAbierta(oscuro));
                    }

                    if (celda.estaDesactivada()) {
                        btn.setIcon(iconoDesactivada);
                        btn.setText("");
                    } else if (celda.esMina()) {
                        btn.setIcon(celda == celdaDetonada ? iconoExplosion : iconoMina);
                        btn.setText("");
                    } else {
                        btn.setIcon(null);
                        int ady = celda.getMinasAdyacentes();
                        if (ady > 0) {
                            btn.setText(String.valueOf(ady));
                            btn.setForeground(GestorTema.getColorNumero(ady, oscuro));
                        } else {
                            btn.setText("");
                        }
                    }
                } else if (derrota && celda.esMina()) {
                    btn.setBackground(GestorTema.getCeldaAbierta(oscuro));
                    btn.setIcon(iconoMina);
                    btn.setText("");
                } else {
                    btn.setBackground(GestorTema.getCeldaTapada(oscuro));
                    btn.setForeground(GestorTema.getTexto(oscuro));
                    btn.setText("");
                    if (celda.tieneBandera()) {
                        btn.setIcon(iconoBandera);
                    } else if (celda.tieneInterrogacion()) {
                        btn.setIcon(iconoDuda);
                    } else if (celda.estaDesactivada()) {
                        btn.setIcon(iconoDesactivada);
                    } else {
                        btn.setIcon(null);
                    }
                }
            }
        }
    }

    private void iluminarSonar(List<Celda> celdas) {
        if (celdas == null) {
            return;
        }
        for (Celda c : celdas) {
            if (!c.estaRevelada()) {
                botones[c.getFila()][c.getColumna()].setBackground(new Color(254, 240, 138));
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
                construirGrid(t);
            } else if (evento.getTipo() == TipoEventoJuego.PARTIDA_PERDIDA) {
                derrota = true;
                if (evento.getDatos() instanceof Celda c) {
                    celdaDetonada = c;
                }
                refrescarTablero();
            } else if (evento.getTipo() == TipoEventoJuego.PODER_ACTIVADO && evento.getDatos() instanceof ResultadoPoder rp) {
                refrescarTablero();
                if (rp.isEsEscaneoVisual()) {
                    iluminarSonar(rp.getCeldasAfectadas());
                }
            } else {
                if (evento.getTipo() == TipoEventoJuego.DESHACER_REALIZADO) {
                    derrota = false;
                    celdaDetonada = null;
                }
                refrescarTablero();
            }
        });
    }
}
