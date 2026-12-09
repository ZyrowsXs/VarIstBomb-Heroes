package vista;

import excepciones.BuscaminasException;
import patrones.strategy.DificultadExperto;
import patrones.strategy.DificultadIntermedio;
import patrones.strategy.DificultadPersonalizada;
import patrones.strategy.DificultadPrincipiante;
import patrones.strategy.IDificultadStrategy;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

public class DialogoConfiguracion extends JDialog {
    private final JComboBox<String> comboPreset;
    private final JTextField txtFilas = new JTextField("10", 5);
    private final JTextField txtCols = new JTextField("10", 5);
    private final JTextField txtMinas = new JTextField("15", 5);
    private final JLabel lblResumenPreset = new JLabel();
    private IDificultadStrategy dificultadElegida;

    public DialogoConfiguracion(JFrame owner) {
        super(owner, "Configuracion de Tablero", true);
        setSize(390, 290);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(GestorTema.fondo());

        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setBackground(GestorTema.fondo());
        centro.setBorder(BorderFactory.createEmptyBorder(12, 14, 4, 14));

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBackground(GestorTema.panel());
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GestorTema.borde()),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        comboPreset = new JComboBox<>(new String[]{"Principiante", "Intermedio", "Experto", "Personalizada"});
        comboPreset.setBackground(GestorTema.input());
        comboPreset.setForeground(GestorTema.texto());
        comboPreset.setFont(GestorTema.fuente(Font.PLAIN, 13));

        estilizarCampo(txtFilas);
        estilizarCampo(txtCols);
        estilizarCampo(txtMinas);

        form.add(crearEtiqueta("Modo de Juego:"));
        form.add(comboPreset);
        form.add(crearEtiqueta("Filas (5-40):"));
        form.add(txtFilas);
        form.add(crearEtiqueta("Columnas (5-40):"));
        form.add(txtCols);
        form.add(crearEtiqueta("Minas:"));
        form.add(txtMinas);

        lblResumenPreset.setForeground(GestorTema.acentoTitulo());
        lblResumenPreset.setFont(GestorTema.fuente(Font.ITALIC, 12));
        lblResumenPreset.setBorder(BorderFactory.createEmptyBorder(2, 4, 0, 4));

        centro.add(form, BorderLayout.CENTER);
        centro.add(lblResumenPreset, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        comboPreset.addActionListener(e -> togglePersonalizado());
        togglePersonalizado();

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        footer.setBackground(GestorTema.fondo());
        footer.setBorder(BorderFactory.createEmptyBorder(0, 8, 6, 8));
        JButton btnOk = new JButton("Aplicar");
        JButton btnCancel = new JButton("Cancelar");
        GestorTema.estilizarBotonAcento(btnOk, GestorTema.ENERGIA, Color.WHITE);
        GestorTema.estilizarBoton(btnCancel);

        btnOk.addActionListener(e -> confirmar());
        btnCancel.addActionListener(e -> dispose());
        footer.add(btnCancel);
        footer.add(btnOk);
        add(footer, BorderLayout.SOUTH);
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(GestorTema.texto());
        lbl.setFont(GestorTema.fuente(Font.BOLD, 12));
        return lbl;
    }

    private void estilizarCampo(JTextField campo) {
        campo.setBackground(GestorTema.input());
        campo.setForeground(GestorTema.texto());
        campo.setCaretColor(GestorTema.texto());
        campo.setFont(GestorTema.fuenteMono(Font.PLAIN, 13));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GestorTema.borde()),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));
    }

    private void togglePersonalizado() {
        String opcion = (String) comboPreset.getSelectedItem();
        boolean custom = "Personalizada".equals(opcion);
        txtFilas.setEnabled(custom);
        txtCols.setEnabled(custom);
        txtMinas.setEnabled(custom);
        String resumen = switch (opcion != null ? opcion : "") {
            case "Principiante" -> "Principiante: 8x8 · 10 minas";
            case "Intermedio" -> "Intermedio: 16x16 · 40 minas";
            case "Experto" -> "Experto: 16x30 · 99 minas";
            default -> "Personalizada: 5–40 filas/cols";
        };
        lblResumenPreset.setText(resumen);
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
        } catch (BuscaminasException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dimension Invalida", JOptionPane.WARNING_MESSAGE);
        }
    }

    public IDificultadStrategy getDificultadElegida() {
        return dificultadElegida;
    }
}
