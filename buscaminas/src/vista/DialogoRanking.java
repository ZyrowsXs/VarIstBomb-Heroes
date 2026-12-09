package vista;

import persistencia.RegistroRanking;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.util.List;

public class DialogoRanking extends JDialog {
    private final HistorialPartidasTableModel topModel = new HistorialPartidasTableModel();
    private final HistorialPartidasTableModel historialModel = new HistorialPartidasTableModel();
    private final JButton btnExportarCSV = new JButton("Exportar a CSV...");

    public DialogoRanking(JFrame owner) {
        super(owner, "Salon de la Fama e Historial", true);
        setSize(720, 450);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(GestorTema.fondo());

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(GestorTema.panel());
        tabs.setForeground(GestorTema.texto());
        tabs.setFont(GestorTema.fuente(Font.BOLD, 12));
        tabs.setBorder(BorderFactory.createEmptyBorder(8, 10, 0, 10));
        tabs.addTab("Top 10 Mejores Tiempos", crearPanelTabla(topModel));
        tabs.addTab("Historial Completo", crearPanelTabla(historialModel));
        add(tabs, BorderLayout.CENTER);

        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        panelSur.setBackground(GestorTema.fondo());
        panelSur.setBorder(BorderFactory.createEmptyBorder(0, 8, 6, 8));
        JButton btnCerrar = new JButton("Cerrar");
        GestorTema.estilizarBotonAcento(btnExportarCSV, GestorTema.ENERGIA, Color.WHITE);
        GestorTema.estilizarBoton(btnCerrar);

        btnCerrar.addActionListener(e -> dispose());
        panelSur.add(btnExportarCSV);
        panelSur.add(btnCerrar);
        add(panelSur, BorderLayout.SOUTH);
    }

    private JScrollPane crearPanelTabla(HistorialPartidasTableModel model) {
        JTable tabla = new JTable(model);
        tabla.setRowHeight(28);
        tabla.setRowSorter(new TableRowSorter<>(model));
        tabla.setBackground(GestorTema.panel());
        tabla.setForeground(GestorTema.texto());
        tabla.setGridColor(GestorTema.borde());
        tabla.setSelectionBackground(GestorTema.celdaHover());
        tabla.setSelectionForeground(GestorTema.texto());
        tabla.setFont(GestorTema.fuente(Font.PLAIN, 12));
        tabla.setFillsViewportHeight(true);

        JTableHeader header = tabla.getTableHeader();
        header.setBackground(GestorTema.celdaOculta());
        header.setForeground(GestorTema.texto());
        header.setFont(GestorTema.fuente(Font.BOLD, 12));
        header.setOpaque(true);

        DefaultTableCellRenderer zebraRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component comp = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                if (!isSelected) {
                    comp.setBackground(row % 2 == 0 ? GestorTema.panel() : GestorTema.tablaZebra());
                    comp.setForeground(GestorTema.texto());
                }
                return comp;
            }
        };

        TableColumnModel colModel = tabla.getColumnModel();
        int[] anchos = {130, 125, 145, 100, 85, 95};
        for (int i = 0; i < 5 && i < colModel.getColumnCount(); i++) {
            colModel.getColumn(i).setCellRenderer(zebraRenderer);
        }
        if (colModel.getColumnCount() > 5) {
            colModel.getColumn(5).setCellRenderer(new EstadoPartidaTableCellRenderer());
        }
        for (int i = 0; i < anchos.length && i < colModel.getColumnCount(); i++) {
            colModel.getColumn(i).setPreferredWidth(anchos[i]);
        }

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBackground(GestorTema.panel());
        scroll.getViewport().setBackground(GestorTema.panel());
        scroll.setBorder(BorderFactory.createLineBorder(GestorTema.borde()));
        return scroll;
    }

    public void setDatos(List<RegistroRanking> topRecords, List<RegistroRanking> historial) {
        topModel.setDatos(topRecords);
        historialModel.setDatos(historial);
    }

    public void addExportarListener(ActionListener listener) {
        btnExportarCSV.addActionListener(listener);
    }

    public List<RegistroRanking> getHistorialActual() {
        return historialModel.getDatos();
    }
}
