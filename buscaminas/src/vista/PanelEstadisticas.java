package vista;

import patrones.observer.EventoJuego;
import patrones.observer.IObserver;
import patrones.observer.TipoEventoJuego;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.function.IntSupplier;

public class PanelEstadisticas extends JPanel implements IObserver {
    private final JLabel lblMinas;
    private final JLabel lblTiempo;
    private final JLabel lblEstado;
    private IntSupplier proveedorMinas;

    public PanelEstadisticas() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(270, 155));
        setMaximumSize(new Dimension(270, 180));
        setAlignmentX(Component.LEFT_ALIGNMENT);

        lblMinas = new JLabel("Minas restantes: 0");
        lblMinas.setIcon(GestorRecursos.getIcono(GestorRecursos.MINA, 18));
        lblMinas.setIconTextGap(8);
        lblMinas.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblTiempo = new JLabel("Tiempo: 00:00");
        lblTiempo.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblEstado = new JLabel(formatearEstado("Listo"));
        lblEstado.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(lblMinas);
        add(Box.createVerticalStrut(6));
        add(lblTiempo);
        add(Box.createVerticalStrut(6));
        add(lblEstado);

        aplicarTema();
    }

    public void aplicarTema() {
        setBackground(GestorTema.panel());
        setBorder(GestorTema.bordeTarjeta("Telemetria de Partida"));

        lblMinas.setFont(GestorTema.fuente(Font.BOLD, 13));
        lblMinas.setForeground(GestorTema.minasTexto());

        lblTiempo.setFont(GestorTema.fuenteMono(Font.BOLD, 16));
        lblTiempo.setForeground(GestorTema.acentoTitulo());

        lblEstado.setFont(GestorTema.fuente(Font.PLAIN, 12));
        lblEstado.setForeground(GestorTema.textoSecundario());
        repaint();
    }

    private String formatearEstado(String texto) {
        return "<html><body style='width:225px'>Estado: " + texto + "</body></html>";
    }

    public void setProveedorMinas(IntSupplier proveedorMinas) {
        this.proveedorMinas = proveedorMinas;
    }

    public void actualizarMinas(int minas) {
        lblMinas.setText("Minas restantes: " + minas);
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
                lblEstado.setText(formatearEstado("Listo"));
            } else if (evento.getMensaje() != null
                    && !(evento.getTipo() == TipoEventoJuego.ENERGIA_ACTUALIZADA
                    && "Energia consumida".equals(evento.getMensaje()))) {
                lblEstado.setText(formatearEstado(evento.getMensaje()));
            }
        });
    }
}
