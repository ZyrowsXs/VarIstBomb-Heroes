package controlador;

import modelo.Tablero;
import patrones.strategy.IDificultadStrategy;
import javax.swing.JProgressBar;
import javax.swing.SwingWorker;
import java.util.List;
import java.util.function.Consumer;

public class GeneradorTableroWorker extends SwingWorker<Tablero, Integer> {
    private final IDificultadStrategy estrategia;
    private final JProgressBar barra;
    private final Consumer<Tablero> callback;

    public GeneradorTableroWorker(IDificultadStrategy estrategia, JProgressBar barra, Consumer<Tablero> callback) {
        this.estrategia = estrategia;
        this.barra = barra;
        this.callback = callback;
    }

    @Override
    protected Tablero doInBackground() throws Exception {
        publish(30);
        Tablero tablero = new Tablero(estrategia.getFilas(), estrategia.getColumnas(), estrategia.getTotalMinas());
        publish(100);
        return tablero;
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
            if (callback != null) {
                callback.accept(get());
            }
        } catch (Exception ignored) {
        }
    }
}
