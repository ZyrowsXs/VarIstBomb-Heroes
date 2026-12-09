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
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class DialogoSeleccionHeroe extends JDialog {
    private final JComboBox<Heroe> comboHeroes;
    private final DefaultListModel<String> listModel;
    private final JList<String> listaDetalles;
    private Heroe seleccionado;

    public DialogoSeleccionHeroe(JFrame owner, List<Heroe> heroesDisponibles) {
        super(owner, "Seleccionar Heroe Tactico", true);
        setSize(440, 290);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JPanel panelTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTop.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        panelTop.add(new JLabel("Elige tu personaje:"));
        comboHeroes = new JComboBox<>(heroesDisponibles.toArray(new Heroe[0]));
        panelTop.add(comboHeroes);
        add(panelTop, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        listaDetalles = new JList<>(listModel);
        JScrollPane scroll = new JScrollPane(listaDetalles);
        scroll.setBorder(BorderFactory.createTitledBorder("Especificaciones y Habilidades"));
        add(scroll, BorderLayout.CENTER);

        comboHeroes.addActionListener(e -> actualizarDetalles());
        actualizarDetalles();

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAceptar = new JButton("Confirmar Heroe");
        JButton btnCancelar = new JButton("Cancelar");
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
            listModel.addElement("Rol: " + h.getRol());
            listModel.addElement("Poder Activo: " + h.getPoderStrategy().getNombre());
            listModel.addElement("Efecto: " + h.getPoderStrategy().getDescripcion());
            listModel.addElement("Costo Energia: " + h.getPoderStrategy().getCostoEnergia() + " pts");
            listModel.addElement("Habilidad Pasiva: " + h.getPasivaDescripcion());
        }
    }

    public Heroe getHeroeSeleccionado() {
        return seleccionado;
    }
}
