package vista;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * Carga, escala y cachea los recursos gráficos PNG desde /vista/imagenes/.
 */
public final class GestorRecursos {

    public static final String BANDERA = "bandera.png";
    public static final String DUDA = "duda.png";
    public static final String MINA = "mina.png";
    public static final String EXPLOSION = "explosion.png";
    public static final String MINA_DESACTIVADA = "mina_desactivada.png";
    public static final String ESCUDO = "escudo.png";

    private static final String RUTA_BASE = "/vista/imagenes/";
    private static final Map<String, ImageIcon> CACHE = new ConcurrentHashMap<>();

    private GestorRecursos() {
    }

    public static ImageIcon getIcono(String archivo, int tam) {
        if (archivo == null || archivo.isBlank() || tam <= 0) {
            return null;
        }
        String clave = archivo + "@" + tam;
        ImageIcon enCache = CACHE.get(clave);
        if (enCache != null) {
            return enCache;
        }

        URL url = GestorRecursos.class.getResource(RUTA_BASE + archivo);
        if (url == null) {
            return null;
        }

        try {
            BufferedImage imagen = ImageIO.read(url);
            if (imagen == null) {
                return null;
            }
            Image escalada = imagen.getScaledInstance(tam, tam, Image.SCALE_SMOOTH);
            ImageIcon icono = new ImageIcon(escalada);
            CACHE.putIfAbsent(clave, icono);
            return CACHE.get(clave);
        } catch (IOException e) {
            return null;
        }
    }

    public static ImageIcon getIconoHeroe(String nombreHeroe, int tam) {
        if (nombreHeroe == null || nombreHeroe.isBlank()) {
            return null;
        }
        String norm = nombreHeroe.trim().toLowerCase(Locale.ROOT);
        String archivo;
        if (norm.contains("zapador")) {
            archivo = "zapador.png";
        } else if (norm.contains("explorador")) {
            archivo = "explorador.png";
        } else if (norm.contains("ingeniero")) {
            archivo = "ingeniero.png";
        } else if (norm.contains("crono") || norm.contains("mago")) {
            archivo = "mago.png";
        } else {
            return null;
        }
        return getIcono(archivo, tam);
    }
}
