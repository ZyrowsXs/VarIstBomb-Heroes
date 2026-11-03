package modelo;

public class Celda {
    private final int fila;
    private final int columna;
    private boolean esMina;
    private boolean revelada;
    private  boolean marcadaBandera;
    private int minasAdyacentes;
    private boolean desactivada;

    public Celda(int fila, int columna)
    {
        this.fila = fila;
        this.columna = columna;
        this.esMina = false;
        this.revelada = false;
        this.marcadaBandera = false;
        this.minasAdyacentes = 0;
        this.desactivada = false;
    }

    public boolean revelar()
    {
        if(!this.revelada && !this.marcadaBandera)
        {
            this.revelada = true;
            return true;
        }
        return false;
    }

    public void ocultar()
    {
        this.revelada = false;
    }

    public void alternarBandera()
    {
        if (!this.revelada)
        {
            this.marcadaBandera = !this.marcadaBandera;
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

    public int getFila() {return this.fila;}
    public int getColumna() {return this.columna;}
    public boolean esMina() {return this.esMina && !this.desactivada;}
    public void setMina(boolean esMina) {this.esMina = esMina;}
    public boolean estaRevelada() {return this.revelada;}
    public boolean tieneBandera() {return this.marcadaBandera;}
    public int getMinasAdyaacentes() {return this.minasAdyacentes;}
    public  void setMinasAdyacentes(int minasAdyacentes) {this.minasAdyacentes = minasAdyacentes;}
    public boolean estaDesactivada() {return desactivada;}
}
