package Vista;

import Permanencia.GestorLog;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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
    private String usuarioIngresado;
    private String nivelSeleccionado;
    private String heroeSeleccionado;
    private int filasPersonalizadas;
    private int columnasPersonalizadas;
    private int minasPersonalizadas;
    private ActionListener alIniciar;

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

    public void setAlIniciar(ActionListener listener) {
        this.alIniciar = listener;
    }

    public String getUsuarioIngresado() {
        return usuarioIngresado != null ? usuarioIngresado : campoUsuario.getText().trim();
    }

    public String getNivelSeleccionado() {
        return nivelSeleccionado != null ? nivelSeleccionado : (String) comboDificultad.getSelectedItem();
    }

    public String getHeroeSeleccionado() {
        return heroeSeleccionado != null ? heroeSeleccionado : (String) comboHeroe.getSelectedItem();
    }

    public boolean isOscuro() {
        return oscuro;
    }

    public int getFilasPersonalizadas() {
        return filasPersonalizadas;
    }

    public int getColumnasPersonalizadas() {
        return columnasPersonalizadas;
    }

    public int getMinasPersonalizadas() {
        return minasPersonalizadas;
    }

    private void aplicarTema() {
        getContentPane().setBackground(GestorTema.getFondo(oscuro));
        GestorTema.aplicarEnPaneles(oscuro, panelFormulario, panelBotones);
        GestorTema.aplicarEnEtiquetas(oscuro, etiquetaUsuario, etiquetaContra, etiquetaDificultad, etiquetaHeroe);
        GestorTema.aplicarEnCampoTexto(oscuro, campoUsuario);
        GestorTema.aplicarEnCampoTexto(oscuro, campoContrasenia);
        GestorTema.actualizarBotonTema(oscuro, botonTema);
        etiquetaTitulo.setForeground(oscuro ? new Color(130, 170, 255) : new Color(25, 42, 86));
    }

    private boolean validarDimensionesPersonalizadas() {
        try {
            int f = Integer.parseInt(JOptionPane.showInputDialog(this, "ingresa filas minimo 4"));
            int c = Integer.parseInt(JOptionPane.showInputDialog(this, "ingresa columnas minimo 4"));
            int maxMinas = (f * c) - 10;
            int minas = Integer.parseInt(JOptionPane.showInputDialog(this, "ingresa minas entre 1 y " + maxMinas));

            if (f < 4 || c < 4 || minas < 1 || minas > maxMinas) {
                JOptionPane.showMessageDialog(this, "valores fuera de rango", "error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            this.filasPersonalizadas = f;
            this.columnasPersonalizadas = c;
            this.minasPersonalizadas = minas;
            return true;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ingresa solo numeros validos", "error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private class ManejadorLogin implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evento) {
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

                if ("Personalizada".equals(nivel) && !validarDimensionesPersonalizadas()) {
                    return;
                }

                this.setDatos(usuario, nivel, heroe);
                GestorLog.registrarAcceso(usuario, nivel + " heroe " + heroe);

                JOptionPane.showMessageDialog(
                    VentanaLogin.this,
                    "bienvenido " + usuario + " heroe " + heroe + " dificultad " + nivel,
                    "acceso concedido",
                    JOptionPane.INFORMATION_MESSAGE
                );

                if (alIniciar != null) {
                    alIniciar.actionPerformed(new ActionEvent(VentanaLogin.this, ActionEvent.ACTION_PERFORMED, "INICIAR"));
                }
            }
        }

        private void setDatos(String usuario, String nivel, String heroe) {
            usuarioIngresado = usuario;
            nivelSeleccionado = nivel;
            heroeSeleccionado = heroe;
        }
    }
}
