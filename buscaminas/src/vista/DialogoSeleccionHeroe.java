package vista;

import modelo.Heroe;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

public class DialogoSeleccionHeroe extends JDialog {
    private final JComboBox<Heroe> comboHeroes;
    private final DefaultListModel<String> listModel;
    private final JList<String> listaDetalles;
    private final JLabel lblIconoHeroe;
    private final JLabel lblTituloHeroe;
    private final JLabel lblRolHeroe;
    private Heroe seleccionado;

    public DialogoSeleccionHeroe(JFrame owner, List<Heroe> heroesDisponibles) {
        super(owner, "Seleccionar Heroe Tactico", true);
        setSize(500, 340);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(GestorTema.fondo());

        JPanel panelTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelTop.setBackground(GestorTema.fondo());
        panelTop.setBorder(BorderFactory.createEmptyBorder(6, 8, 0, 8));
        JLabel lblElegir = new JLabel("Elige tu personaje:");
        lblElegir.setForeground(GestorTema.texto());
        lblElegir.setFont(GestorTema.fuente(Font.BOLD, 13));
        panelTop.add(lblElegir);

        comboHeroes = new JComboBox<>(heroesDisponibles.toArray(new Heroe[0]));
        comboHeroes.setBackground(GestorTema.input());
        comboHeroes.setForeground(GestorTema.texto());
        comboHeroes.setFont(GestorTema.fuente(Font.PLAIN, 13));
        panelTop.add(comboHeroes);
        add(panelTop, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new BorderLayout(8, 8));
        panelCentro.setBackground(GestorTema.fondo());
        panelCentro.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        JPanel panelCabeceraHeroe = new JPanel(new BorderLayout(12, 4));
        panelCabeceraHeroe.setBackground(GestorTema.panel());
        panelCabeceraHeroe.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GestorTema.borde()),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        lblIconoHeroe = new JLabel();
        lblIconoHeroe.setPreferredSize(new Dimension(56, 56));
        lblIconoHeroe.setHorizontalAlignment(SwingConstants.CENTER);
        lblIconoHeroe.setVerticalAlignment(SwingConstants.CENTER);
        panelCabeceraHeroe.add(lblIconoHeroe, BorderLayout.WEST);

        JPanel panelTextosHeroe = new JPanel(new GridLayout(2, 1, 0, 2));
        panelTextosHeroe.setOpaque(false);
        lblTituloHeroe = new JLabel();
        lblTituloHeroe.setForeground(GestorTema.acentoTitulo());
        lblTituloHeroe.setFont(GestorTema.fuente(Font.BOLD, 15));
        lblRolHeroe = new JLabel();
        lblRolHeroe.setForeground(GestorTema.textoSecundario());
        lblRolHeroe.setFont(GestorTema.fuente(Font.PLAIN, 12));
        panelTextosHeroe.add(lblTituloHeroe);
        panelTextosHeroe.add(lblRolHeroe);
        panelCabeceraHeroe.add(panelTextosHeroe, BorderLayout.CENTER);
        panelCentro.add(panelCabeceraHeroe, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        listaDetalles = new JList<>(listModel);
        listaDetalles.setBackground(GestorTema.panel());
        listaDetalles.setForeground(GestorTema.texto());
        listaDetalles.setSelectionBackground(GestorTema.celdaHover());
        listaDetalles.setSelectionForeground(GestorTema.texto());
        listaDetalles.setFont(GestorTema.fuente(Font.PLAIN, 12));

        JScrollPane scroll = new JScrollPane(listaDetalles);
        scroll.setBackground(GestorTema.panel());
        scroll.getViewport().setBackground(GestorTema.panel());
        scroll.setBorder(GestorTema.bordeTarjeta("Especificaciones y Habilidades"));
        panelCentro.add(scroll, BorderLayout.CENTER);
        add(panelCentro, BorderLayout.CENTER);

        comboHeroes.addActionListener(e -> actualizarDetalles());
        actualizarDetalles();

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        panelBotones.setBackground(GestorTema.fondo());
        panelBotones.setBorder(BorderFactory.createEmptyBorder(0, 8, 6, 8));
        JButton btnAceptar = new JButton("Confirmar Heroe");
        JButton btnCancelar = new JButton("Cancelar");
        GestorTema.estilizarBotonAcento(btnAceptar, GestorTema.ENERGIA, Color.WHITE);
        GestorTema.estilizarBoton(btnCancelar);

        btnAceptar.addActionListener(e -> {
            seleccionado = (Heroe) comboHeroes.getSelectedItem();
            dispose();
        });
        btnCancelar.addActionListener(e -> {
            seleccionado = null;
            dispose();
        });
        panelBotones.add(btnCancelar);
        panelBotones.add(btnAceptar);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private void actualizarDetalles() {
        Heroe h = (Heroe) comboHeroes.getSelectedItem();
        listModel.clear();
        if (h != null) {
            lblIconoHeroe.setIcon(GestorRecursos.getIconoHeroe(h.getNombre(), 56));
            lblTituloHeroe.setText(h.getNombre());
            lblRolHeroe.setText(h.getRol());
            listModel.addElement("Rol: " + h.getRol());
            listModel.addElement("Poder Activo: " + h.getPoderStrategy().getNombre());
            listModel.addElement("Efecto: " + h.getPoderStrategy().getDescripcion());
            listModel.addElement("Costo Energia: " + h.getPoderStrategy().getCostoEnergia() + " pts");
            listModel.addElement("Habilidad Pasiva: " + h.getPasivaDescripcion());
        } else {
            lblIconoHeroe.setIcon(null);
            lblTituloHeroe.setText("");
            lblRolHeroe.setText("");
        }
    }

    public Heroe getHeroeSeleccionado() {
        return seleccionado;
    }
}
