package vista;

import modelo.Heroe;
import patrones.observer.EventoJuego;
import patrones.observer.IObserver;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionListener;

public class PanelHeroe extends JPanel implements IObserver {
    private final JLabel lblRetrato;
    private final JLabel lblNombre;
    private final JLabel lblRol;
    private final JLabel lblPasiva;
    private final JLabel lblEscudo;
    private final JProgressBar barraEnergia;
    private final JButton btnActivarPoder;
    private Heroe heroeActual;

    public PanelHeroe() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(270, 260));
        setMaximumSize(new Dimension(270, 320));
        setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel cabecera = new JPanel(new BorderLayout(8, 0));
        cabecera.setOpaque(false);
        cabecera.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecera.setMaximumSize(new Dimension(250, 56));

        lblRetrato = new JLabel();
        lblRetrato.setPreferredSize(new Dimension(48, 48));

        JPanel colInfo = new JPanel();
        colInfo.setLayout(new BoxLayout(colInfo, BoxLayout.Y_AXIS));
        colInfo.setOpaque(false);

        lblNombre = new JLabel("Heroe: -");
        lblNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblRol = new JLabel("-");
        lblRol.setAlignmentX(Component.LEFT_ALIGNMENT);

        colInfo.add(Box.createVerticalGlue());
        colInfo.add(lblNombre);
        colInfo.add(Box.createVerticalStrut(2));
        colInfo.add(lblRol);
        colInfo.add(Box.createVerticalGlue());

        cabecera.add(lblRetrato, BorderLayout.WEST);
        cabecera.add(colInfo, BorderLayout.CENTER);

        lblPasiva = new JLabel(formatearPasiva("-"));
        lblPasiva.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblEscudo = new JLabel("Sin escudo activo");
        lblEscudo.setIcon(GestorRecursos.getIcono(GestorRecursos.ESCUDO, 18));
        lblEscudo.setIconTextGap(6);
        lblEscudo.setAlignmentX(Component.LEFT_ALIGNMENT);

        barraEnergia = new JProgressBar(0, 100);
        barraEnergia.setStringPainted(true);
        barraEnergia.setOpaque(true);
        barraEnergia.setAlignmentX(Component.LEFT_ALIGNMENT);
        barraEnergia.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        btnActivarPoder = new JButton("Activar Poder");
        btnActivarPoder.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnActivarPoder.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        add(cabecera);
        add(Box.createVerticalStrut(8));
        add(lblPasiva);
        add(Box.createVerticalStrut(8));
        add(lblEscudo);
        add(Box.createVerticalStrut(8));
        add(barraEnergia);
        add(Box.createVerticalStrut(10));
        add(btnActivarPoder);

        aplicarTema();
    }

    public void aplicarTema() {
        setBackground(GestorTema.panel());
        setBorder(GestorTema.bordeTarjeta("Heroe Tactico"));

        lblNombre.setFont(GestorTema.fuente(Font.BOLD, 14));
        lblNombre.setForeground(GestorTema.texto());

        lblRol.setFont(GestorTema.fuente(Font.PLAIN, 11));
        lblRol.setForeground(GestorTema.textoSecundario());

        lblPasiva.setFont(GestorTema.fuente(Font.ITALIC, 11));
        lblPasiva.setForeground(GestorTema.textoSecundario());

        actualizarColorEscudo();

        barraEnergia.setFont(GestorTema.fuente(Font.BOLD, 11));
        barraEnergia.setForeground(GestorTema.ENERGIA);
        barraEnergia.setBackground(GestorTema.input());

        GestorTema.estilizarBotonAcento(btnActivarPoder, GestorTema.PODER_FONDO, GestorTema.PODER_TEXTO);
        repaint();
    }

    private String formatearPasiva(String descripcion) {
        return "<html><body style='width:225px'>Pasiva: " + descripcion + "</body></html>";
    }

    private void actualizarColorEscudo() {
        boolean activo = heroeActual != null && heroeActual.isEscudoActivo();
        lblEscudo.setFont(GestorTema.fuente(activo ? Font.BOLD : Font.PLAIN, 12));
        lblEscudo.setForeground(activo ? GestorTema.acentoTitulo() : GestorTema.textoSecundario());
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
        lblRetrato.setIcon(GestorRecursos.getIconoHeroe(heroeActual.getNombre(), 48));
        lblNombre.setText(heroeActual.getNombre());
        lblRol.setText(heroeActual.getRol());
        lblPasiva.setText(formatearPasiva(heroeActual.getPasivaDescripcion()));
        lblEscudo.setText(heroeActual.isEscudoActivo() ? "Escudo activo" : "Sin escudo activo");
        actualizarColorEscudo();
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
