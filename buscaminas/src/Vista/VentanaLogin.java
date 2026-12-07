package Vista;

import Permanencia.GestorLog;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class VentanaLogin extends JFrame {

    private boolean oscuro;

    private final JLabel etiquetaTitulo;
    private final JLabel etiquetaUsuario;
    private final JLabel etiquetaContra;
    private final JLabel etiquetaDificultad;
    private final JLabel etiquetaHeroe;

    private final JTextField campoUsuario;
    private final JPasswordField campoContrasenia;
    private final JComboBox<String> comboDificultad;
    private final JComboBox<String> comboHeroe;

    private final JButton botonIngresar;
    private final JButton botonLimpiar;
    private final JButton botonTema;

    private final JPanel panelFormulario;
    private final JPanel panelBotones;

    public VentanaLogin() {
        super("buscaminas heroes acceso");
        this.oscuro = false;
        setLayout(new BorderLayout(15, 15));

        etiquetaTitulo = new JLabel("buscaminas heroes", SwingConstants.CENTER);
        etiquetaTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(etiquetaTitulo, BorderLayout.NORTH);

        panelFormulario = new JPanel(new GridLayout(4, 2, 10, 12));

        etiquetaUsuario = new JLabel("nombre del usuario");
        campoUsuario = new JTextField(15);
        campoUsuario.setToolTipText("ingresa tu nick");

        etiquetaContra = new JLabel("contrasena");
        campoContrasenia = new JPasswordField(15);
        campoContrasenia.setToolTipText("ingresa tu clave");

        etiquetaDificultad = new JLabel("dificultad inicial");
        String[] niveles = {
            "Principiante (8x8)",
            "Intermedio (16x16)",
            "Experto (16x30)",
            "Personalizada"
        };
        comboDificultad = new JComboBox<>(niveles);

        etiquetaHeroe = new JLabel("elige tu heroe");
        String[] heroes = {
            "Zapador",
            "Ingeniero",
            "Crono-Agente",
            "Explorador"
        };
        comboHeroe = new JComboBox<>(heroes);

        panelFormulario.add(etiquetaUsuario);
        panelFormulario.add(campoUsuario);
        panelFormulario.add(etiquetaContra);
        panelFormulario.add(campoContrasenia);
        panelFormulario.add(etiquetaDificultad);
        panelFormulario.add(comboDificultad);
        panelFormulario.add(etiquetaHeroe);
        panelFormulario.add(comboHeroe);
        add(panelFormulario, BorderLayout.CENTER);

        panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        botonIngresar = new JButton("iniciar partida");
        botonLimpiar = new JButton("limpiar");
        botonTema = new JButton("tema oscuro");
        panelBotones.add(botonIngresar);
        panelBotones.add(botonLimpiar);
        panelBotones.add(botonTema);
        add(panelBotones, BorderLayout.SOUTH);

        aplicarTema();

        ManejadorLogin manejador = new ManejadorLogin();
        botonIngresar.addActionListener(manejador);
        botonLimpiar.addActionListener(manejador);
        botonTema.addActionListener(manejador);
        campoContrasenia.addActionListener(manejador);
    }

    private void aplicarTema() {
        if (oscuro) {
            Color fondo = new Color(35, 39, 46);
            Color caja = new Color(55, 60, 70);
            Color texto = Color.WHITE;

            getContentPane().setBackground(fondo);
            panelFormulario.setBackground(fondo);
            panelBotones.setBackground(fondo);

            etiquetaTitulo.setForeground(new Color(130, 170, 255));
            etiquetaUsuario.setForeground(texto);
            etiquetaContra.setForeground(texto);
            etiquetaDificultad.setForeground(texto);
            etiquetaHeroe.setForeground(texto);

            campoUsuario.setBackground(caja);
            campoUsuario.setForeground(texto);
            campoUsuario.setCaretColor(texto);

            campoContrasenia.setBackground(caja);
            campoContrasenia.setForeground(texto);
            campoContrasenia.setCaretColor(texto);

            botonTema.setText("tema claro");
        } else {
            Color fondo = new Color(240, 240, 240);

            getContentPane().setBackground(fondo);
            panelFormulario.setBackground(fondo);
            panelBotones.setBackground(fondo);

            etiquetaTitulo.setForeground(new Color(25, 42, 86));
            etiquetaUsuario.setForeground(Color.BLACK);
            etiquetaContra.setForeground(Color.BLACK);
            etiquetaDificultad.setForeground(Color.BLACK);
            etiquetaHeroe.setForeground(Color.BLACK);

            campoUsuario.setBackground(Color.WHITE);
            campoUsuario.setForeground(Color.BLACK);
            campoUsuario.setCaretColor(Color.BLACK);

            campoContrasenia.setBackground(Color.WHITE);
            campoContrasenia.setForeground(Color.BLACK);
            campoContrasenia.setCaretColor(Color.BLACK);

            botonTema.setText("tema oscuro");
        }
    }

    private class ManejadorLogin implements java.awt.event.ActionListener {
        @Override
        public void actionPerformed(java.awt.event.ActionEvent evento) {

            if (evento.getSource() == botonTema) {
                oscuro = !oscuro;
                aplicarTema();
            } else if (evento.getSource() == botonLimpiar) {
                campoUsuario.setText("");
                campoContrasenia.setText("");
                comboDificultad.setSelectedIndex(0);
                comboHeroe.setSelectedIndex(0);
                campoUsuario.requestFocus();
            } else if (evento.getSource() == botonIngresar || evento.getSource() == campoContrasenia) {
                String usuario = campoUsuario.getText().trim();
                String contrasenia = new String(campoContrasenia.getPassword());
                String nivel = (String) comboDificultad.getSelectedItem();
                String heroe = (String) comboHeroe.getSelectedItem();

                if (usuario.isEmpty() || contrasenia.isEmpty()) {
                    JOptionPane.showMessageDialog(
                        VentanaLogin.this,
                        "por favor completa los campos compadre",
                        "campos vacios",
                        JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                int f = 8;
                int c = 8;
                int minas = 10;

                if (nivel.contains("16x16")) {
                    f = 16;
                    c = 16;
                    minas = 40;
                } else if (nivel.contains("16x30")) {
                    f = 16;
                    c = 30;
                    minas = 99;
                } else if (nivel.equals("Personalizada")) {
                    try {
                        f = Integer.parseInt(JOptionPane.showInputDialog(VentanaLogin.this, "ingresa filas minimo 4"));
                        c = Integer.parseInt(JOptionPane.showInputDialog(VentanaLogin.this, "ingresa columnas minimo 4"));
                        int maxMinas = (f * c) - 10;
                        minas = Integer.parseInt(JOptionPane.showInputDialog(VentanaLogin.this, "ingresa minas entre 1 y " + maxMinas));

                        if (f < 4 || c < 4 || minas < 1 || minas > maxMinas) {
                            JOptionPane.showMessageDialog(VentanaLogin.this, "valores fuera de rango", "error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(VentanaLogin.this, "ingresa solo numeros validos", "error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }

                GestorLog.registrarAcceso(usuario, nivel + " heroe " + heroe);

                JOptionPane.showMessageDialog(
                    VentanaLogin.this,
                    "bienvenido " + usuario + " heroe " + heroe + " dificultad " + nivel,
                    "acceso concedido",
                    JOptionPane.INFORMATION_MESSAGE
                );

                VentanaJuego juego = new VentanaJuego(usuario, heroe, f, c, minas, oscuro);
                juego.setVisible(true);
                VentanaLogin.this.dispose();
            }
        }
    }
}