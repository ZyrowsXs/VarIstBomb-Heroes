package vista;

import modelo.Heroe;
import patrones.observer.EventoJuego;
import patrones.observer.IObserver;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;

public class PanelHeroe extends JPanel implements IObserver {
    private final JLabel lblNombre;
    private final JLabel lblPasiva;
    private final JProgressBar barraEnergia;
    private final JButton btnActivarPoder;
    private Heroe heroeActual;

    public PanelHeroe() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createTitledBorder("Heroe Tactico"));
        setBackground(Color.WHITE);

        lblNombre = new JLabel("Heroe: -");
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPasiva = new JLabel("Pasiva: -");
        lblPasiva.setFont(new Font("Segoe UI", Font.ITALIC, 11));

        barraEnergia = new JProgressBar(0, 100);
        barraEnergia.setStringPainted(true);
        barraEnergia.setForeground(new Color(2, 132, 199));

        btnActivarPoder = new JButton("Activar Poder");
        btnActivarPoder.setBackground(new Color(234, 88, 12));
        btnActivarPoder.setForeground(Color.WHITE);

        add(lblNombre);
        add(Box.createVerticalStrut(4));
        add(lblPasiva);
        add(Box.createVerticalStrut(8));
        add(barraEnergia);
        add(Box.createVerticalStrut(8));
        add(btnActivarPoder);
    }

    public void setHeroe(Heroe heroe) {
        this.heroeActual = heroe;
        refrescarDatos();
    }

    public void addPoderListener(ActionListener listener) {
        btnActivarPoder.addActionListener(listener);
    }

    public void setModoPoderActivo(boolean activo) {
        btnActivarPoder.setText(activo ? "Haz clic en el tablero..." : "Activar Poder");
    }

    private void refrescarDatos() {
        if (heroeActual == null) return;
        lblNombre.setText(heroeActual.getNombre());
        lblPasiva.setText("Pasiva: " + heroeActual.getPasivaDescripcion());
        barraEnergia.setMaximum(heroeActual.getEnergiaMaxima());
        barraEnergia.setValue(heroeActual.getEnergiaActual());
        barraEnergia.setString("Energia: " + heroeActual.getEnergiaActual() + "/" + heroeActual.getEnergiaMaxima());
        btnActivarPoder.setEnabled(heroeActual.tieneEnergiaSuficiente());
    }

    @Override
    public void actualizar(EventoJuego evento) {
        SwingUtilities.invokeLater(this::refrescarDatos);
    }
}
