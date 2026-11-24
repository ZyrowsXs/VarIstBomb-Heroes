package modelo;

import excepciones.PoderSinEnergiaException;
import patrones.strategy.IPoderStrategy;
import patrones.strategy.ResultadoPoder;

public class Heroe {
    private final String nombre;
    private final String descripcion;
    private IPoderStrategy poderStrategy;
    private int energiaActual;
    private final int energiaMaxima;
    private boolean  escudoActivo;

    public Heroe(String nombre, String descripcion,IPoderStrategy poderStrategy, int energiaMaxima)
    {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.energiaMaxima = energiaMaxima;
        this.poderStrategy = poderStrategy;
        this.energiaActual = energiaMaxima;
        this.escudoActivo = nombre.contains("Zapador");
    }

    public ResultadoPoder ejecutarPoder(Tablero tablero, int fila, int col)
    {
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
        this.energiaActual = Math.min(this.energiaMaxima, this.energiaActual + puntos);
    }

    public void consumirEnergia(int costo)
    {
        this.energiaActual = Math.max(0, this.energiaActual - costo);
    }

    public boolean tieneEnergiaSuficiente(){
        return this.energiaActual >= this.poderStrategy.getCostoEnergia();
    }

    public boolean consumirEscudo(){
        if (this.escudoActivo)
        {
            this.escudoActivo = false;
            return true;
        }
        return false;
    }

    public void setPoderStrategy(IPoderStrategy strategy) { this.poderStrategy = strategy; }
    public IPoderStrategy getPoderStrategy() { return poderStrategy; }
    public String getNombre() { return nombre; }
    public int getEnergiaActual() { return energiaActual; }
    public int getEnergiaMaxima() { return energiaMaxima; }
}

