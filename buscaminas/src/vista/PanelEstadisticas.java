package vista;

import patrones.observer.EventoJuego;
import patrones.observer.IObserver;
import patrones.observer.TipoEventoJuego;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Font;
import java.util.function.IntSupplier;

public class PanelEstadisticas extends JPanel implements IObserver {
    private final JLabel lblMinas;
    private final JLabel lblTiempo;
    private final JLabel lblEstado;
    private IntSupplier proveedorMinas;

    public PanelEstadisticas() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createTitledBorder("Telemetria de Partida"));
        setBackground(Color.WHITE);

        lblMinas = new JLabel("Minas restantes: 0");
        lblTiempo = new JLabel("Tiempo: 00:00");
        lblEstado = new JLabel("Estado: Listo");

        Font f = new Font("Segoe UI", Font.BOLD, 13);
        lblMinas.setFont(f);
        lblTiempo.setFont(f);
        lblEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        add(lblMinas);
        add(Box.createVerticalStrut(6));
        add(lblTiempo);
        add(Box.createVerticalStrut(6));
        add(lblEstado);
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
                lblEstado.setText("Estado: Listo");
            } else if (evento.getMensaje() != null) {
                lblEstado.setText("Estado: " + evento.getMensaje());
            }
        });
    }
}
