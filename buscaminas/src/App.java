import Vista.VentanaLogin;
import controlador.JuegoController;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaLogin ventana = new VentanaLogin();
            ventana.setAlIniciar(e -> {
                if ("Personalizada".equals(ventana.getNivelSeleccionado())) {
                    JuegoController.iniciarDesdeLoginPersonalizado(
                            ventana.getUsuarioIngresado(),
                            ventana.getFilasPersonalizadas(),
                            ventana.getColumnasPersonalizadas(),
                            ventana.getMinasPersonalizadas(),
                            ventana.getHeroeSeleccionado(),
                            ventana.isOscuro()
                    );
                } else {
                    JuegoController.iniciarDesdeLogin(
                            ventana.getUsuarioIngresado(),
                            ventana.getNivelSeleccionado(),
                            ventana.getHeroeSeleccionado(),
                            ventana.isOscuro()
                    );
                }
                ventana.dispose();
            });
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setSize(440, 300);
            ventana.setLocationRelativeTo(null);
            ventana.setResizable(false);
            ventana.setVisible(true);
        });
    }
}
