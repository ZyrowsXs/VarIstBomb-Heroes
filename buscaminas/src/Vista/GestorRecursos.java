package Vista;

import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;

public class GestorRecursos {

    public static ImageIcon cargarIcono(String nombreArchivo, int ancho, int alto) {
        URL url = GestorRecursos.class.getResource("/Vista/imagenes/" + nombreArchivo);
        if (url == null) {
            return null;
        }
        ImageIcon original = new ImageIcon(url);
        Image img = original.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    public static ImageIcon cargarHeroe(String nombreHeroe, int ancho, int alto) {
        String archivo = "explorador.png";
        if (nombreHeroe != null) {
            if (nombreHeroe.contains("Zapador")) {
                archivo = "zapador.png";
            } else if (nombreHeroe.contains("Ingeniero")) {
                archivo = "ingeniero.png";
            } else if (nombreHeroe.contains("Crono")) {
                archivo = "mago.png";
            }
        }
        return cargarIcono(archivo, ancho, alto);
    }
}
