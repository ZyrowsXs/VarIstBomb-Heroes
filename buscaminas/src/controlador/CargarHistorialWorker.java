package controlador;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.SwingWorker;
import persistencia.IPersistenciaDAO;
import persistencia.PartidaDTO;
import persistencia.RegistroRanking;

public class CargarHistorialWorker extends SwingWorker<List<RegistroRanking>, Integer> {
    private final IPersistenciaDAO dao;
    private final JProgressBar barra;
    private final Consumer<List<RegistroRanking>> alFinalizar;

    public CargarHistorialWorker(IPersistenciaDAO dao, JProgressBar barra, Consumer<List<RegistroRanking>> alFinalizar) {
        this.dao = dao;
        this.barra = barra;
        this.alFinalizar = alFinalizar;
    }

    @Override
    protected List<RegistroRanking> doInBackground() throws Exception {
        publish(20);
        Thread.sleep(150);
        publish(60);
        List<PartidaDTO> partidas = dao.listarPartidas();
        List<RegistroRanking> historial = new ArrayList<>();
        for (PartidaDTO p : partidas) {
            historial.add(new RegistroRanking(
                    p.getIdPartida(),
                    p.getJugador(),
                    p.getDificultad(),
                    p.getTiempoSegundos(),
                    p.getHeroe(),
                    p.getFecha() != null ? p.getFecha() : "",
                    p.getResultado()
            ));
        }
        Thread.sleep(100);
        publish(100);
        return historial;
    }

    @Override
    protected void process(List<Integer> chunks) {
        if (barra != null && !chunks.isEmpty()) {
            int ultimo = chunks.get(chunks.size() - 1);
            barra.setValue(ultimo);
            barra.setString("Cargando registros (" + ultimo + "%)...");
        }
    }

    @Override
    protected void done() {
        try {
            List<RegistroRanking> resultado = get();
            if (barra != null) {
                barra.setString("Carga completada (" + resultado.size() + " registros).");
            }
            if (alFinalizar != null) {
                alFinalizar.accept(resultado);
            }
        } catch (Exception e) {
            if (barra != null) {
                barra.setString("Error en carga.");
            }
            JOptionPane.showMessageDialog(null, "Error al cargar historial: " + e.getMessage(),
                    "Error de Persistencia", JOptionPane.ERROR_MESSAGE);
        }
    }
}
