package Vista;

import java.awt.Color;
import java.awt.Font;
import java.util.function.IntSupplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;
import patrones.observer.EventoJuego;
import patrones.observer.IObserver;
import patrones.observer.TipoEventoJuego;

public class PanelEstadisticas extends JPanel implements IObserver {
    private final JLabel lblJugador;
    private final JLabel lblMinas;
    private final JLabel lblTiempo;
    private final JLabel lblEstado;
    private final TitledBorder borde;
    private IntSupplier proveedorMinas;
    private boolean oscuro;

    public PanelEstadisticas() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        borde = BorderFactory.createTitledBorder("Telemetria de Partida");
        setBorder(borde);

        lblJugador = new JLabel("Jugador: -");
        lblMinas = new JLabel("Minas restantes: 0");
        lblTiempo = new JLabel("Tiempo: 00:00");
        lblEstado = new JLabel("Estado: Listo");

        Font f = new Font("SansSerif", Font.BOLD, 13);
        lblJugador.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblMinas.setFont(f);
        lblTiempo.setFont(f);
        lblEstado.setFont(new Font("SansSerif", Font.PLAIN, 12));

        add(lblJugador);
        add(Box.createVerticalStrut(6));
        add(lblMinas);
        add(Box.createVerticalStrut(6));
        add(lblTiempo);
        add(Box.createVerticalStrut(6));
        add(lblEstado);

        aplicarTema(false);
    }

    public void setJugador(String jugador) {
        lblJugador.setText("Jugador: " + jugador);
    }

    public void setProveedorMinas(IntSupplier proveedorMinas) {
        this.proveedorMinas = proveedorMinas;
    }

    public void actualizarMinas(int minas) {
        lblMinas.setText("Minas restantes: " + minas);
    }

    public void aplicarTema(boolean oscuro) {
        this.oscuro = oscuro;
        setBackground(oscuro ? new Color(45, 50, 60) : Color.WHITE);
        Color texto = GestorTema.getTexto(oscuro);
        borde.setTitleColor(texto);
        lblJugador.setForeground(texto);
        lblTiempo.setForeground(texto);
        lblEstado.setForeground(texto);
        lblMinas.setForeground(oscuro ? new Color(255, 110, 110) : new Color(185, 28, 28));
        repaint();
    }

    @Override
    public void actualizar(EventoJuego evento) {
        SwingUtilities.invokeLater(() -> {
            if (proveedorMinas != null) {
                lblMinas.setText("Minas restantes: " + proveedorMinas.getAsInt());
            }
            if (evento.getTipo() == TipoEventoJuego.TIEMPO_ACTUALIZADO && evento.getDatos() instanceof Integer seg) {
                lblTiempo.setText(String.format("Tiempo: %02d:%02d", seg / 60, seg % 60));
            } else if (evento.getTipo() == TipoEventoJuego.PARTIDA_REINICIADA) {
                lblTiempo.setText("Tiempo: 00:00");
                lblEstado.setText("Estado: Listo");
            } else if (evento.getMensaje() != null) {
                lblEstado.setText("Estado: " + evento.getMensaje());
            }
        });
    }
}
