package vista;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;
import java.awt.Font;

public class EstadoPartidaTableCellRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus, int row, int col) {
        Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(GestorTema.fuente(Font.BOLD, 12));
        setBorder(new EmptyBorder(0, 8, 0, 8));

        if (!isSelected) {
            String texto = String.valueOf(value);
            if ("VICTORIA".equalsIgnoreCase(texto)) {
                comp.setBackground(GestorTema.victoriaFondo());
                comp.setForeground(GestorTema.victoriaTexto());
            } else if ("DERROTA".equalsIgnoreCase(texto)) {
                comp.setBackground(GestorTema.derrotaFondo());
                comp.setForeground(GestorTema.derrotaTexto());
            } else {
                comp.setBackground(GestorTema.panel());
                comp.setForeground(GestorTema.texto());
            }
        }
        return comp;
    }
}
