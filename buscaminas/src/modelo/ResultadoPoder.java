package modelo;

import java.util.List;

public class ResultadoPoder {
    private final boolean exito;
    private final String mensaje;
    private final List<Celda> celdasAfectadas;
    private final int energiaConsumida;
    private final int segundosCongelados;
    private final boolean esEscaneoVisual;

    public ResultadoPoder(boolean exito, String mensaje, List<Celda> celdasAfectadas, int energiaConsumida) {
        this(exito, mensaje, celdasAfectadas, energiaConsumida, 0, false);
    }

    public ResultadoPoder(boolean exito, String mensaje, List<Celda> celdasAfectadas,
                          int energiaConsumida, int segundosCongelados, boolean esEscaneoVisual) {
        this.exito = exito;
        this.mensaje = mensaje;
        this.celdasAfectadas = celdasAfectadas;
        this.energiaConsumida = energiaConsumida;
        this.segundosCongelados = segundosCongelados;
        this.esEscaneoVisual = esEscaneoVisual;
    }

    public boolean isExito() { return exito; }
    public String getMensaje() { return mensaje; }
    public List<Celda> getCeldasAfectadas() { return celdasAfectadas; }
    public int getEnergiaConsumida() { return energiaConsumida; }
    public int getSegundosCongelados() { return segundosCongelados; }

    public boolean isEsEscaneoVisual() { return esEscaneoVisual; }
}
