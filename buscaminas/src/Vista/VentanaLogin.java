package Vista;

import Permanencia.GestorLog;
import controlador.JuegoController;
import excepciones.PersistenciaException;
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
import modelo.Heroe;
import modelo.JuegoModelo;
import patrones.command.GestorComandos;
import patrones.strategy.DificultadExperto;
import patrones.strategy.DificultadIntermedio;
import patrones.strategy.DificultadPersonalizada;
import patrones.strategy.DificultadPrincipiante;
import patrones.strategy.IDificultadStrategy;
import patrones.strategy.PoderDesactivacionZapador;
import patrones.strategy.PoderPerforacionIngeniero;
import patrones.strategy.PoderRebobinadoCrono;
import patrones.strategy.PoderSonarExplorador;
import persistencia.IPersistenciaDAO;
import persistencia.SQLitePartidaDAO;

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

    private Heroe crearHeroe(String nombreHeroe) {
        if (nombreHeroe.equals("Zapador")) {
            return new Heroe("Zapador", "Desactivador", "Escudo antiexplosivos", new PoderDesactivacionZapador(), 100, true);
        } else if (nombreHeroe.equals("Ingeniero")) {
            return new Heroe("Ingeniero", "Perforador", "Revela celdas seguras", new PoderPerforacionIngeniero(), 100, false);
        } else if (nombreHeroe.equals("Crono-Agente")) {
            return new Heroe("Crono-Agente", "Temporal", "Congela el tiempo", new PoderRebobinadoCrono(), 100, false);
        } else {
            return new Heroe("Explorador", "Rastreador", "Escanea zona 3x3", new PoderSonarExplorador(), 100, false);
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
                String nombreHeroe = (String) comboHeroe.getSelectedItem();

                if (usuario.isEmpty() || contrasenia.isEmpty()) {
                    JOptionPane.showMessageDialog(
                        VentanaLogin.this,
                        "por favor completa los campos compadre",
                        "campos vacios",
                        JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                IDificultadStrategy estrategia;

                if (nivel.contains("16x16")) {
                    estrategia = new DificultadIntermedio();
                } else if (nivel.contains("16x30")) {
                    estrategia = new DificultadExperto();
                } else if (nivel.equals("Personalizada")) {
                    try {
                        int f = Integer.parseInt(JOptionPane.showInputDialog(VentanaLogin.this, "ingresa filas minimo 4"));
                        int c = Integer.parseInt(JOptionPane.showInputDialog(VentanaLogin.this, "ingresa columnas minimo 4"));
                        int maxMinas = (f * c) - 10;
                        int minas = Integer.parseInt(JOptionPane.showInputDialog(VentanaLogin.this, "ingresa minas entre 1 y " + maxMinas));
                        estrategia = new DificultadPersonalizada(f, c, minas);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(VentanaLogin.this, "ingresa solo numeros validos", "error", JOptionPane.ERROR_MESSAGE);
                        return;
                    } catch (IllegalArgumentException ex) {
                        JOptionPane.showMessageDialog(VentanaLogin.this, ex.getMessage(), "error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } else {
                    estrategia = new DificultadPrincipiante();
                }

                Heroe heroe = crearHeroe(nombreHeroe);
                JuegoModelo modelo = new JuegoModelo(estrategia, heroe);
                GestorComandos gestorCmd = new GestorComandos();

                IPersistenciaDAO dao = null;
                try {
                    dao = new SQLitePartidaDAO();
                } catch (PersistenciaException ex) {
                    dao = null;
                }

                JuegoController controller = new JuegoController(modelo, gestorCmd, dao);

                GestorLog.registrarAcceso(usuario, estrategia.getNombre() + " heroe " + nombreHeroe);

                JOptionPane.showMessageDialog(
                    VentanaLogin.this,
                    "bienvenido " + usuario + " heroe " + nombreHeroe + " dificultad " + estrategia.getNombre(),
                    "acceso concedido",
                    JOptionPane.INFORMATION_MESSAGE
                );

                VentanaJuego juego = new VentanaJuego(usuario, modelo, controller, gestorCmd, dao, oscuro);
                juego.setVisible(true);
                VentanaLogin.this.dispose();
            }
        }
    }
}