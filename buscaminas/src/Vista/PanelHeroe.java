package Vista;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;
import modelo.Heroe;
import patrones.observer.EventoJuego;
import patrones.observer.IObserver;

public class PanelHeroe extends JPanel implements IObserver {
    private final JLabel lblNombre;
    private final JLabel lblPasiva;
    private final JLabel lblEscudo;
    private final JProgressBar barraEnergia;
    private final JButton btnActivarPoder;
    private final ImageIcon iconoEscudo;
    private final TitledBorder borde;
    private Heroe heroeActual;

    public PanelHeroe() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        borde = BorderFactory.createTitledBorder("Heroe Tactico");
        setBorder(borde);

        iconoEscudo = GestorRecursos.cargarIcono("escudo.png", 22, 22);

        lblNombre = new JLabel("Heroe: -");
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblPasiva = new JLabel("Pasiva: -");
        lblPasiva.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblEscudo = new JLabel("Escudo: Inactivo");
        lblEscudo.setFont(new Font("SansSerif", Font.PLAIN, 11));

        barraEnergia = new JProgressBar(0, 100);
        barraEnergia.setStringPainted(true);
        barraEnergia.setForeground(new Color(2, 132, 199));

        btnActivarPoder = new JButton("Activar Poder");
        btnActivarPoder.setOpaque(true);
        btnActivarPoder.setBackground(new Color(234, 88, 12));
        btnActivarPoder.setForeground(Color.WHITE);
        btnActivarPoder.setBorderPainted(false);

        add(lblNombre);
        add(Box.createVerticalStrut(4));
        add(lblPasiva);
        add(Box.createVerticalStrut(4));
        add(lblEscudo);
        add(Box.createVerticalStrut(8));
        add(barraEnergia);
        add(Box.createVerticalStrut(8));
        add(btnActivarPoder);

        aplicarTema(false);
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

    public void aplicarTema(boolean oscuro) {
        setBackground(oscuro ? new Color(45, 50, 60) : Color.WHITE);
        Color texto = GestorTema.getTexto(oscuro);
        borde.setTitleColor(texto);
        lblNombre.setForeground(texto);
        lblPasiva.setForeground(oscuro ? new Color(190, 200, 215) : Color.DARK_GRAY);
        lblEscudo.setForeground(texto);
        repaint();
    }

    private void refrescarDatos() {
        if (heroeActual == null) {
            return;
        }
        lblNombre.setText(heroeActual.getNombre());
        lblNombre.setIcon(GestorRecursos.cargarHeroe(heroeActual.getNombre(), 32, 32));
        lblPasiva.setText("Pasiva: " + heroeActual.getPasivaDescripcion());

        if (heroeActual.isEscudoActivo()) {
            lblEscudo.setText("Escudo: Activo");
            lblEscudo.setIcon(iconoEscudo);
        } else {
            lblEscudo.setText("Escudo: Inactivo");
            lblEscudo.setIcon(null);
        }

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
