import controlador.JuegoController;
import modelo.Heroe;
import modelo.JuegoModelo;
import patrones.strategy.DificultadPrincipiante;
import patrones.strategy.PoderDesactivacionZapador;
import persistencia.ArchivoSerializadoDAO;
import persistencia.IPersistenciaDAO;
import persistencia.SQLitePartidaDAO;
import vista.VentanaPrincipal;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            Heroe heroeInicial = new Heroe(
                    "Zapador Tactico",
                    "Defensa y Desactivacion",
                    "Traje Antiexplosivos (1 escudo)",
                    new PoderDesactivacionZapador(),
                    100,
                    true
            );
            JuegoModelo modelo = new JuegoModelo(new DificultadPrincipiante(), heroeInicial);
            VentanaPrincipal vista = new VentanaPrincipal();
            IPersistenciaDAO dao = crearPersistencia();
            JuegoController controller = new JuegoController(modelo, vista, dao);
            controller.iniciar();
        });
    }

    private static IPersistenciaDAO crearPersistencia() {
        try {
            Class.forName("org.sqlite.JDBC");
            return new SQLitePartidaDAO("buscaminas.db");
        } catch (Throwable ex) {
            return new ArchivoSerializadoDAO("buscaminas_historial.dat");
        }
    }
}
