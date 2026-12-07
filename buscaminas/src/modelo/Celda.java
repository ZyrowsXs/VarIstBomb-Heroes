package modelo;

import java.io.Serializable;

public class Celda implements Serializable{
    private static final long serialVersionUID = 1L;
    public enum Marca{
        NINGUNA,
        BANDERA,
        INTERROGACION
    }

    private final int fila;
    private final int columna;
    private boolean esMina;
    private boolean revelada;
    private Marca marca;
    private int minasAdyacentes;
    private boolean desactivada;

    public Celda(int fila, int columna)
    {
        this.fila = fila;
        this.columna = columna;
        this.esMina = false;
        this.revelada = false;
        this.marca = Marca.NINGUNA;
        this.minasAdyacentes = 0;
        this.desactivada = false;
    }

    public boolean revelar()
    {
        if(!this.revelada && this.marca != Marca.BANDERA)
        {
            this.revelada = true;
            this.marca = Marca.NINGUNA;
            return true;
        }
        return false;
    }

    public void ocultar()
    {
        this.revelada = false;
    }

    public void alternarMarca()
    {
        if (revelada)
        {
            return;
        }
        else{
            switch (marca) {
                case NINGUNA -> marca = Marca.BANDERA;
                case BANDERA -> marca = Marca.INTERROGACION;
                case INTERROGACION -> marca = Marca.NINGUNA;
            }
        }
    }

    public void desactivarMina()
    {
        if(this.esMina)
        {
            this.esMina = false;
            this.desactivada = true;
        }
    }

    public void reactivarMina(){
        if(desactivada)
        {
            esMina = true;
            desactivada = false;
        }
    }

    public int getFila() { return fila; }
    public int getColumna() { return columna; }
    public boolean esMina() { return esMina && !desactivada; }
    public void setEsMina(boolean esMina) { this.esMina = esMina; }
    public boolean estaRevelada() { return revelada; }
    public boolean tieneBandera() { return marca == Marca.BANDERA; }
    public boolean tieneInterrogacion() { return marca == Marca.INTERROGACION; }
    public Marca getMarca() { return marca; }
    public void setMarca(Marca marca) { this.marca = marca; }
    public int getMinasAdyacentes() { return minasAdyacentes; }
    public void setMinasAdyacentes(int minasAdyacentes) { this.minasAdyacentes = minasAdyacentes; }
    public boolean estaDesactivada() { return desactivada; }
}
