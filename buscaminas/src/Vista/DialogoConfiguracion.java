package Vista;

import excepciones.BuscaminasException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import patrones.strategy.DificultadExperto;
import patrones.strategy.DificultadIntermedio;
import patrones.strategy.DificultadPersonalizada;
import patrones.strategy.DificultadPrincipiante;
import patrones.strategy.IDificultadStrategy;

public class DialogoConfiguracion extends JDialog {
    private final JComboBox<String> comboPreset;
    private final JTextField txtFilas = new JTextField("10", 5);
    private final JTextField txtCols = new JTextField("10", 5);
    private final JTextField txtMinas = new JTextField("15", 5);
    private IDificultadStrategy dificultadElegida;

    public DialogoConfiguracion(JFrame owner) {
        super(owner, "Configuracion de Tablero", true);
        setSize(360, 250);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        comboPreset = new JComboBox<>(new String[]{"Principiante", "Intermedio", "Experto", "Personalizada"});
        form.add(new JLabel("Modo de Juego:"));
        form.add(comboPreset);
        form.add(new JLabel("Filas (4-40):"));
        form.add(txtFilas);
        form.add(new JLabel("Columnas (4-40):"));
        form.add(txtCols);
        form.add(new JLabel("Minas:"));
        form.add(txtMinas);

        comboPreset.addActionListener(e -> togglePersonalizado());
        togglePersonalizado();
        add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnOk = new JButton("Aplicar");
        JButton btnCancel = new JButton("Cancelar");
        btnOk.addActionListener(e -> confirmar());
        btnCancel.addActionListener(e -> dispose());
        footer.add(btnCancel);
        footer.add(btnOk);
        add(footer, BorderLayout.SOUTH);
    }

    private void togglePersonalizado() {
        boolean custom = "Personalizada".equals(comboPreset.getSelectedItem());
        txtFilas.setEnabled(custom);
        txtCols.setEnabled(custom);
        txtMinas.setEnabled(custom);
    }

    private void confirmar() {
        String opcion = (String) comboPreset.getSelectedItem();
        try {
            dificultadElegida = switch (opcion) {
                case "Principiante" -> new DificultadPrincipiante();
                case "Intermedio" -> new DificultadIntermedio();
                case "Experto" -> new DificultadExperto();
                default -> new DificultadPersonalizada(
                    Integer.parseInt(txtFilas.getText().trim()),
                    Integer.parseInt(txtCols.getText().trim()),
                    Integer.parseInt(txtMinas.getText().trim()));
            };
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingresa valores numericos validos.", "Error de Entrada",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | BuscaminasException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dimension Invalida", JOptionPane.WARNING_MESSAGE);
        }
    }

    public IDificultadStrategy getDificultadElegida() {
        return dificultadElegida;
    }
}
