package Vista;

import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.Border;

public class GestorTema {

    private static final Color FONDO_OSCURO = new Color(35, 39, 46);
    private static final Color CAJA_OSCURA = new Color(55, 60, 70);
    private static final Color CELDA_TAPADA_OSCURA = new Color(72, 79, 94);
    private static final Color CELDA_ABIERTA_OSCURA = new Color(45, 50, 60);
    private static final Color BORDE_OSCURO = new Color(95, 104, 122);

    private static final Color FONDO_CLARO = new Color(240, 240, 240);
    private static final Color CELDA_TAPADA_CLARA = new Color(210, 214, 220);
    private static final Color CELDA_ABIERTA_CLARA = new Color(242, 244, 247);
    private static final Color BORDE_CLARO = new Color(165, 170, 180);

    private static final Color MINA_DETONADA = new Color(220, 80, 80);

    public static Color getFondo(boolean oscuro) {
        return oscuro ? FONDO_OSCURO : FONDO_CLARO;
    }

    public static Color getTexto(boolean oscuro) {
        return oscuro ? Color.WHITE : Color.BLACK;
    }

    public static Color getCeldaTapada(boolean oscuro) {
        return oscuro ? CELDA_TAPADA_OSCURA : CELDA_TAPADA_CLARA;
    }

    public static Color getCeldaAbierta(boolean oscuro) {
        return oscuro ? CELDA_ABIERTA_OSCURA : CELDA_ABIERTA_CLARA;
    }

    public static Color getMinaDetonada() {
        return MINA_DETONADA;
    }

    public static Border getBordeCelda(boolean oscuro) {
        return BorderFactory.createLineBorder(oscuro ? BORDE_OSCURO : BORDE_CLARO, 1);
    }

    public static void aplicarEnPaneles(boolean oscuro, JPanel... paneles) {
        Color fondo = getFondo(oscuro);
        for (JPanel panel : paneles) {
            panel.setBackground(fondo);
        }
    }

    public static void aplicarEnEtiquetas(boolean oscuro, JLabel... etiquetas) {
        Color texto = getTexto(oscuro);
        for (JLabel etiqueta : etiquetas) {
            etiqueta.setForeground(texto);
        }
    }

    public static void aplicarEnCampoTexto(boolean oscuro, JTextField campo) {
        Color texto = getTexto(oscuro);
        campo.setBackground(oscuro ? CAJA_OSCURA : Color.WHITE);
        campo.setForeground(texto);
        campo.setCaretColor(texto);
    }

    public static void actualizarBotonTema(boolean oscuro, JButton botonTema) {
        botonTema.setText(oscuro ? "tema claro" : "tema oscuro");
    }

    public static Color getColorNumero(int numero, boolean oscuro) {
        if (oscuro) {
            if (numero == 1) {
                return new Color(100, 180, 255);
            } else if (numero == 2) {
                return new Color(110, 235, 110);
            } else if (numero == 3) {
                return new Color(255, 110, 110);
            } else if (numero == 4) {
                return new Color(185, 145, 255);
            } else if (numero == 5) {
                return new Color(255, 175, 85);
            } else if (numero == 6) {
                return Color.CYAN;
            }
            return Color.WHITE;
        }
        if (numero == 1) {
            return new Color(0, 80, 220);
        } else if (numero == 2) {
            return new Color(0, 140, 0);
        } else if (numero == 3) {
            return Color.RED;
        } else if (numero == 4) {
            return new Color(0, 0, 130);
        } else if (numero == 5) {
            return new Color(140, 0, 0);
        } else if (numero == 6) {
            return new Color(0, 140, 140);
        }
        return Color.BLACK;
    }
}
