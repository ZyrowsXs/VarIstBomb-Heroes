package controlador;

import modelo.*;
import patrones.command.*;
import persistencia.*;

import javax.swing.*;
import java.util.List;
import java.util.function.Consumer;

public class CargarPartidaWorker extends SwingWorker<PartidaDTO, Integer> {
    private final IPersistenciaDAO dao;
    private final int idPartida;
    private final JProgressBar barra;
    private final Consumer<PartidaDTO> callback;

    public CargarPartidaWorker(IPersistenciaDAO dao, int idPartida, JProgressBar barra, Consumer<PartidaDTO> callback) {
        this.dao = dao;
        this.idPartida = idPartida;
        this.barra = barra;
        this.callback = callback;
    }

    @Override
    protected PartidaDTO doInBackground() throws Exception {
        publish(25);
        Thread.sleep(150);
        publish(60);
        PartidaDTO dto = dao.cargarPartida(idPartida);
        publish(100);
        return dto;
    }

    @Override
    protected void process(List<Integer> chunks) {
        if (barra != null && !chunks.isEmpty()) {
            barra.setValue(chunks.get(chunks.size() - 1));
        }
    }

    @Override
    protected void done() {
        try {
            PartidaDTO dto = get();
            callback.accept(dto);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al cargar la partida: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}