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
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
public class VentanaLogin extends JFrame{


    private final JLabel etiquetaTitulo;    
    private final JLabel etiquetaUsuario;
    private final JLabel etiquetaContra;
    private final JLabel etiquetaDificultad;


    private final JTextField campoUsuario;          
    private final JPasswordField campoContrasenia; 
    private final JComboBox<String> comboDificultad;

    private final JButton botonIngresar;
    private final JButton botonLimpiar;

    private final JPanel panelFormulario;
    private final JPanel panelBotones;


    public VentanaLogin(){
        super("BucaminasHeores ^^  Acceso ^^ ");
        setLayout(new BorderLayout(15, 15));

        etiquetaTitulo = new JLabel("Buscaminas - HEROES", SwingConstants.CENTER);   
        etiquetaTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        etiquetaTitulo.setForeground(new Color(25, 42, 86));
        add(etiquetaTitulo, BorderLayout.NORTH);

        panelFormulario = new JPanel(new GridLayout(3, 2, 10, 12));
        etiquetaUsuario = new JLabel("Nommbre del usuario");
        campoUsuario = new JTextField(15);
        campoUsuario.setToolTipText("Ingresa tu nick");
        etiquetaContra = new JLabel("Contraseña ");
        campoContrasenia = new JPasswordField(15);
        campoContrasenia.setToolTipText("Ingresa tu clave");
        etiquetaDificultad = new JLabel("Dificultad inicial:");
        String[] niveles = {"Principiante (8x8)", "Intermedio (16x16)", "Experto (16x30)"};
        comboDificultad = new JComboBox<>(niveles);
        panelFormulario.add(etiquetaUsuario);
        panelFormulario.add(campoUsuario);
        panelFormulario.add(etiquetaContra);
        panelFormulario.add(campoContrasenia);
        panelFormulario.add(etiquetaDificultad);
        panelFormulario.add(comboDificultad);
        add(panelFormulario, BorderLayout.CENTER);
        panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        botonIngresar = new JButton("Iniciar Partida");
        botonLimpiar = new JButton("Limpiar");
        panelBotones.add(botonIngresar);
        panelBotones.add(botonLimpiar);
        add(panelBotones, BorderLayout.SOUTH);

        ManejadorLogin manejador = new ManejadorLogin();
        botonIngresar.addActionListener(manejador);
        botonLimpiar.addActionListener(manejador);
        campoContrasenia.addActionListener(manejador);
    }
    private class ManejadorLogin implements java.awt.event.ActionListener {
        @Override
        public void actionPerformed(java.awt.event.ActionEvent evento) {

           
            if (evento.getSource() == botonLimpiar) {
                campoUsuario.setText("");
                campoContrasenia.setText("");
                comboDificultad.setSelectedIndex(0);
                campoUsuario.requestFocus(); 
            } 

            else if (evento.getSource() == botonIngresar || evento.getSource() == campoContrasenia) {
                String usuario = campoUsuario.getText().trim();
                String contrasenia = new String(campoContrasenia.getPassword());
                String nivel = (String) comboDificultad.getSelectedItem();

                if (usuario.isEmpty() || contrasenia.isEmpty()) {
                    javax.swing.JOptionPane.showMessageDialog(
                        VentanaLogin.this,
                        "Por favor completa tu usuario por favor compadre",
                        "Campos incompletos",
                        javax.swing.JOptionPane.WARNING_MESSAGE
                    );                    
                    return;

                }
                GestorLog.registrarAcceso(usuario, nivel);

                javax.swing.JOptionPane.showMessageDialog(
                    VentanaLogin.this,
                    "¡Bienvenido, " + usuario + "Dificultad: " + nivel,
                    "Acceso Concedido",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
    }
}