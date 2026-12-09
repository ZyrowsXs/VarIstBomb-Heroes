package vista;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

public class EstadoPartidaTableCellRenderer extends DefaultTableCellRenderer {
    private static final Color VERDE_FONDO = new Color(232, 245, 233);
    private static final Color VERDE_TEXTO = new Color(27, 94, 32);
    private static final Color ROJO_FONDO = new Color(255, 235, 238);
    private static final Color ROJO_TEXTO = new Color(183, 28, 28);

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus, int row, int col) {
        Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(getFont().deriveFont(Font.BOLD));

        if (!isSelected) {
            String texto = String.valueOf(value);
            if ("VICTORIA".equalsIgnoreCase(texto)) {
                comp.setBackground(VERDE_FONDO);
                comp.setForeground(VERDE_TEXTO);
            } else if ("DERROTA".equalsIgnoreCase(texto)) {
                comp.setBackground(ROJO_FONDO);
                comp.setForeground(ROJO_TEXTO);
            } else {
                comp.setBackground(Color.WHITE);
                comp.setForeground(Color.DARK_GRAY);
            }
        }
        return comp;
    }
}
