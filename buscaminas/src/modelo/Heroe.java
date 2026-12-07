package modelo;

import java.io.Serializable;

import excepciones.PoderSinEnergiaException;
import patrones.strategy.IPoderStrategy;

public class Heroe implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String nombre;
    private final String rol;
    private final String descripcion;
    private transient IPoderStrategy poderStrategy;
    private int energiaActual;
    private final int energiaMaxima;
    private boolean  escudoActivo;

    public Heroe(String nombre,String rol, String descripcion,IPoderStrategy poderStrategy, int energiaMaxima,
        boolean tieneEscudoIncial
    )
    {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.rol = rol;
        this.energiaMaxima = energiaMaxima;
        this.poderStrategy = poderStrategy;
        this.energiaActual = energiaMaxima;
        this.escudoActivo = tieneEscudoIncial;
    }

    public ResultadoPoder ejecutarPoder(Tablero tablero, int fila, int col)
    {
        if (poderStrategy == null)
        {
            throw new IllegalStateException("El heroe no tiene una estrategia de poder asignada.");
        }
        if (!tieneEnergiaSuficiente())
        {
            throw new PoderSinEnergiaException(poderStrategy.getCostoEnergia(), this.energiaActual);
        }
        ResultadoPoder res = this.poderStrategy.ejecutar(tablero, fila, col, this);
        if (res.isExito())
        {
            consumirEnergia(this.poderStrategy.getCostoEnergia());
        }
        return res;
    }

    public void recargarEnergia(int puntos)
    {
        if (puntos > 0)
        {
            this.energiaActual = Math.min(this.energiaMaxima, this.energiaActual + puntos);
        }
    }

    public void consumirEnergia(int costo)
    {
        this.energiaActual = Math.max(0, this.energiaActual - costo);
    }

    public boolean tieneEnergiaSuficiente(){
        return poderStrategy != null && this.energiaActual >= this.poderStrategy.getCostoEnergia();
    }

    public boolean consumirEscudo(){
        if (this.escudoActivo)
        {
            this.escudoActivo = false;
            return true;
        }
        return false;
    }
    public void restaurarEscudo(boolean estado){
        this.escudoActivo = estado;
    }

    public String getNombre() { return nombre; }
    public String getRol() { return rol; }
    public String getPasivaDescripcion() { return descripcion; }
    public IPoderStrategy getPoderStrategy() { return poderStrategy; }
    public void setPoderStrategy(IPoderStrategy poderStrategy) { this.poderStrategy = poderStrategy; }
    public int getEnergiaActual() { return energiaActual; }
    public int getEnergiaMaxima() { return energiaMaxima; }
    public boolean isEscudoActivo() { return escudoActivo; }

    @Override 
    public String toString(){
        return nombre + " (" + rol + ")";
    }
}

