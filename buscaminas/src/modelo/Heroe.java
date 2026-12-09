package modelo;

import excepciones.PoderSinEnergiaException;
import patrones.strategy.IPoderStrategy;
import java.io.Serializable;

public class Heroe implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nombre;
    private final String rol;
    private final String pasivaDescripcion;
    private transient IPoderStrategy poderStrategy;
    private int energiaActual;

private final int energiaMaxima;
private boolean escudoActivo;

public Heroe(String nombre, String rol, String pasivaDescripcion,
             IPoderStrategy poderStrategy, int energiaMaxima, boolean tieneEscudoInicial) {
    this.nombre = nombre;
    this.rol = rol;
    this.pasivaDescripcion = pasivaDescripcion;
    this.poderStrategy = poderStrategy;
    this.energiaMaxima = energiaMaxima;
    this.energiaActual = energiaMaxima;
    this.escudoActivo = tieneEscudoInicial;
}

public ResultadoPoder ejecutarPoder(Tablero tablero, int fila, int col) {
    if (poderStrategy == null) {
        throw new IllegalStateException("El heroe no tiene una estrategia de poder asignada.");
    }
    if (!tieneEnergiaSuficiente()) {
        throw new PoderSinEnergiaException(poderStrategy.getCostoEnergia(), energiaActual);
    }
    ResultadoPoder resultado = poderStrategy.ejecutar(tablero, fila, col, this);
    if (resultado.isExito()) {
        consumirEnergia(poderStrategy.getCostoEnergia());
    }
    return resultado;
}

public void recargarEnergia(int puntos) {
    if (puntos > 0) {
        energiaActual = Math.min(energiaMaxima, energiaActual + puntos);
    }
}

public void consumirEnergia(int costo) {
    energiaActual = Math.max(0, energiaActual - costo);
}

public boolean tieneEnergiaSuficiente() {
    return poderStrategy != null && energiaActual >= poderStrategy.getCostoEnergia();
}

public boolean consumirEscudo() {
    if (escudoActivo) {
        escudoActivo = false;
        return true;
    }
    return false;
}

public void restaurarEscudo(boolean estado) {
    this.escudoActivo = estado;
}

public String getNombre() { return nombre; }
public String getRol() { return rol; }
public String getPasivaDescripcion() { return pasivaDescripcion; }
public IPoderStrategy getPoderStrategy() { return poderStrategy; }
public void setPoderStrategy(IPoderStrategy poderStrategy) { this.poderStrategy = poderStrategy; }
public int getEnergiaActual() { return energiaActual; }
public int getEnergiaMaxima() { return energiaMaxima; }
public boolean isEscudoActivo() { return escudoActivo; }

@Override
public String toString() {
    return nombre + " (" + rol + ")";

    }
}
