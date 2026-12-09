package controlador;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.SwingWorker;
import modelo.Tablero;
import patrones.strategy.IDificultadStrategy;

/**
 * Worker en segundo plano para construir un nuevo tablero sin bloquear el EDT.
 */
public class GeneradorTableroWorker extends SwingWorker<Tablero, Integer> {

    private final IDificultadStrategy estrategia;
    private final JProgressBar barra;
    private final Consumer<Tablero> callback;

    /**
     * Crea un trabajador para generar el tablero segun la estrategia dada.
     */
    public GeneradorTableroWorker(IDificultadStrategy estrategia, JProgressBar barra, Consumer<Tablero> callback) {
        this.estrategia = Objects.requireNonNull(estrategia, "La estrategia de dificultad no puede ser nula.");
        this.barra = barra;
        this.callback = callback;
    }

    @Override
    protected Tablero doInBackground() throws Exception {
        publish(30);
        Tablero tablero = new Tablero(
                estrategia.getFilas(),
                estrategia.getColumnas(),
                estrategia.getTotalMinas()
        );
        publish(100);
        return tablero;
    }

    @Override
    protected void process(List<Integer> chunks) {
        if (barra != null && !chunks.isEmpty()) {
            int ultimo = chunks.get(chunks.size() - 1);
            barra.setValue(ultimo);
            barra.setString("Generando tablero (" + ultimo + "%)...");
        }
    }

    @Override
    protected void done() {
        try {
            Tablero tablero = get();
            if (barra != null) {
                barra.setString("Tablero generado.");
            }
            if (callback != null) {
                callback.accept(tablero);
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (Exception ex) {
            if (barra != null) {
                barra.setString("Error al generar tablero.");
            }
            JOptionPane.showMessageDialog(null, "Error al generar tablero: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
