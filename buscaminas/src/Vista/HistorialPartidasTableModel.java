package Vista;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import persistencia.RegistroRanking;

public class HistorialPartidasTableModel extends AbstractTableModel {
    private final String[] columnas = {"Fecha", "Jugador", "Heroe", "Dificultad", "Tiempo (s)", "Resultado"};
    private final List<RegistroRanking> datos = new ArrayList<>();

    @Override
    public int getRowCount() {
        return datos.size();
    }

    @Override
    public int getColumnCount() {
        return columnas.length;
    }

    @Override
    public String getColumnName(int col) {
        return columnas[col];
    }

    @Override
    public Class<?> getColumnClass(int col) {
        return (col == 4) ? Integer.class : String.class;
    }

    @Override
    public Object getValueAt(int row, int col) {
        RegistroRanking r = datos.get(row);
        return switch (col) {
            case 0 -> r.getFecha();
            case 1 -> r.getJugador();
            case 2 -> r.getHeroe();
            case 3 -> r.getDificultad();
            case 4 -> r.getTiempoSegundos();
            case 5 -> r.getResultado();
            default -> null;
        };
    }

    public void setDatos(List<RegistroRanking> nuevosDatos) {
        this.datos.clear();
        if (nuevosDatos != null) {
            this.datos.addAll(nuevosDatos);
        }
        fireTableDataChanged();
    }

    public List<RegistroRanking> getDatos() {
        return new ArrayList<>(datos);
    }
}
