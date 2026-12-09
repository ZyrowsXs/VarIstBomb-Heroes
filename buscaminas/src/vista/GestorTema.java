package vista;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

/**
 * Gestor centralizado de tema visual (Modo Oscuro por defecto y Modo Claro),
 * paletas de colores, tipografías y helpers de estilizado Swing.
 */
public final class GestorTema {

    private static boolean oscuro = true;

    public static final Color MINA_DETONADA = new Color(220, 80, 80);
    public static final Color SONAR = new Color(254, 240, 138);
    public static final Color ENERGIA = new Color(2, 132, 199);
    public static final Color PODER_FONDO = new Color(234, 88, 12);
    public static final Color PODER_TEXTO = Color.WHITE;
    public static final Color BORDE_PODER = new Color(234, 88, 12);

    private static final Color[] NUMEROS_OSCURO = {
        new Color(100, 180, 255),
        new Color(110, 235, 110),
        new Color(255, 110, 110),
        new Color(185, 145, 255),
        new Color(255, 175, 85),
        Color.CYAN,
        Color.WHITE,
        Color.LIGHT_GRAY
    };

    private static final Color[] NUMEROS_CLARO = {
        new Color(0, 80, 220),
        new Color(0, 140, 0),
        Color.RED,
        new Color(0, 0, 130),
        new Color(140, 0, 0),
        new Color(0, 140, 140),
        Color.BLACK,
        Color.DARK_GRAY
    };

    private GestorTema() {
    }

    public static boolean isOscuro() {
        return oscuro;
    }

    public static void setOscuro(boolean oscuro) {
        GestorTema.oscuro = oscuro;
    }

    public static void alternarTema() {
        oscuro = !oscuro;
    }

    public static Color fondo() {
        return oscuro ? new Color(35, 39, 46) : new Color(240, 240, 240);
    }

    public static Color panel() {
        return oscuro ? new Color(45, 50, 60) : Color.WHITE;
    }

    public static Color input() {
        return oscuro ? new Color(55, 60, 70) : new Color(248, 250, 252);
    }

    public static Color celdaOculta() {
        return oscuro ? new Color(72, 79, 94) : new Color(210, 214, 220);
    }

    public static Color celdaHover() {
        return oscuro ? new Color(88, 97, 115) : new Color(194, 200, 210);
    }

    public static Color celdaRevelada() {
        return oscuro ? new Color(45, 50, 60) : new Color(242, 244, 247);
    }

    public static Color borde() {
        return oscuro ? new Color(95, 104, 122) : new Color(165, 170, 180);
    }

    public static Color texto() {
        return oscuro ? Color.WHITE : new Color(15, 23, 42);
    }

    public static Color textoSecundario() {
        return oscuro ? new Color(190, 200, 215) : new Color(71, 85, 105);
    }

    public static Color acentoTitulo() {
        return oscuro ? new Color(130, 170, 255) : new Color(25, 42, 86);
    }

    public static Color minasTexto() {
        return oscuro ? new Color(255, 110, 110) : new Color(185, 28, 28);
    }

    public static Color tablaZebra() {
        return oscuro ? new Color(52, 58, 70) : new Color(244, 246, 250);
    }

    public static Color victoriaFondo() {
        return oscuro ? new Color(24, 62, 42) : new Color(232, 245, 233);
    }

    public static Color victoriaTexto() {
        return oscuro ? new Color(134, 239, 172) : new Color(27, 94, 32);
    }

    public static Color derrotaFondo() {
        return oscuro ? new Color(76, 29, 36) : new Color(255, 235, 238);
    }

    public static Color derrotaTexto() {
        return oscuro ? new Color(252, 165, 165) : new Color(183, 28, 28);
    }

    public static Color colorNumero(int n) {
        if (n < 1 || n > 8) {
            return texto();
        }
        return oscuro ? NUMEROS_OSCURO[n - 1] : NUMEROS_CLARO[n - 1];
    }

    public static Font fuente(int style, int size) {
        return new Font(Font.SANS_SERIF, style, size);
    }

    public static Font fuenteMono(int style, int size) {
        return new Font(Font.MONOSPACED, style, size);
    }

    public static Border bordeTarjeta(String titulo) {
        TitledBorder titled = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(borde()),
            titulo,
            TitledBorder.LEFT,
            TitledBorder.TOP,
            fuente(Font.BOLD, 12),
            acentoTitulo()
        );
        return BorderFactory.createCompoundBorder(
            titled,
            BorderFactory.createEmptyBorder(8, 10, 10, 10)
        );
    }

    public static void estilizarBoton(JButton btn) {
        if (btn == null) {
            return;
        }
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBackground(celdaOculta());
        btn.setForeground(texto());
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borde()),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
    }

    public static void estilizarBotonAcento(JButton btn, Color bg, Color fg) {
        if (btn == null) {
            return;
        }
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBackground(bg);
        btn.setForeground(fg);
        Color borderCol = bg != null ? bg.darker() : borde();
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderCol),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
    }
}
