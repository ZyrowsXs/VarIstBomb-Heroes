package vista;

import persistencia.RegistroRanking;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import java.util.List;

public class DialogoRanking extends JDialog {
    private final HistorialPartidasTableModel topModel = new HistorialPartidasTableModel();
    private final HistorialPartidasTableModel historialModel = new HistorialPartidasTableModel();
    private final JButton btnExportarCSV = new JButton("Exportar a CSV...");

    public DialogoRanking(JFrame owner) {
        super(owner, "Salon de la Fama e Historial", true);
        setSize(680, 420);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Top 10 Mejores Tiempos", crearPanelTabla(topModel));
        tabs.addTab("Historial Completo", crearPanelTabla(historialModel));
        add(tabs, BorderLayout.CENTER);

        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        panelSur.add(btnExportarCSV);
        panelSur.add(btnCerrar);
        add(panelSur, BorderLayout.SOUTH);
    }

    private JScrollPane crearPanelTabla(HistorialPartidasTableModel model) {
        JTable tabla = new JTable(model);
        tabla.setRowHeight(24);
        tabla.setRowSorter(new TableRowSorter<>(model));
        tabla.getColumnModel().getColumn(5).setCellRenderer(new EstadoPartidaTableCellRenderer());
        return new JScrollPane(tabla);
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
