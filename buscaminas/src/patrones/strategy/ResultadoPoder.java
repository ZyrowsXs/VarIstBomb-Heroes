package patrones.strategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import modelo.Celda;

/**
 * Resultado inmutable de la ejecución de un poder de héroe.
 */
public final class ResultadoPoder {
    private final boolean exito;
    private final String mensaje;
    private final List<Celda> celdasAfectadas;
    private final int minasDetectadas;
    private final int segundosCongelados;
    private final int recargasDeshacer;

    public ResultadoPoder(boolean exito, String mensaje, List<Celda> celdasAfectadas,
                          int minasDetectadas, int segundosCongelados, int recargasDeshacer) {
        this.exito = exito;
        this.mensaje = mensaje;
        this.celdasAfectadas = celdasAfectadas == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(celdasAfectadas));
        this.minasDetectadas = minasDetectadas;
        this.segundosCongelados = segundosCongelados;
        this.recargasDeshacer = recargasDeshacer;
    }

    public boolean isExito() {
        return exito;
    }

    public String getMensaje() {
        return mensaje;
    }

    public List<Celda> getCeldasAfectadas() {
        return celdasAfectadas;
    }

    public int getMinasDetectadas() {
        return minasDetectadas;
    }

    public int getSegundosCongelados() {
        return segundosCongelados;
    }

    public int getRecargasDeshacer() {
        return recargasDeshacer;
    }
}
