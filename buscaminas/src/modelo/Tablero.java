package modelo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

public class Tablero {
    private int filas;
    private int columnas;
    private int totalMinas;
    private Celda[][] celdas;
    private int celdasReveladas;

    private static final int[][] DIRECCIONES = {
        {-1,-1},{-1,0},{-1,1},
        {0,-1},        {0,1},
        {1,-1}, {1,0}, {1,1}
    };

    public Tablero(int filas, int columnas, int totalMinas)
    {
        this.filas = filas;
        this.columnas = columnas;
        this.totalMinas = totalMinas;
        this.celdas = new Celda[this.filas][this.columnas];
        this.celdasReveladas = 0;
        crearCeldasVacias();
    }

    private void crearCeldasVacias(){
        for (int f = 0; f<this.filas; f++)
        {
            for (int c = 0; c<this.columnas; c++)
            {
                celdas[f][c] = new Celda(f, c);
            }
        }
    }

    public void inicializar(int primerF,int primerC)
    {
        sembrarMinasSeguro(primerF, primerC);
        calcularMinasAdyacentes();
    }

    private void sembrarMinasSeguro(int pF, int pC)
    {
        List<int[]> candidatas = new ArrayList<>();
        for (int f = 0; f < this.filas; f++)
        {
            for(int c = 0; c<this.columnas; c++)
            {
                if(Math.abs(f-pF) <= 1 && Math.abs(c-pC) <= 1)
                {
                    continue;
                }
                candidatas.add(new int[]{f,c});
            }
        }
        Collections.shuffle(candidatas);
        int minasASembrar = Math.min(this.totalMinas, candidatas.size());
        for (int i = 0; i<minasASembrar;i++)
        {
            int[] coord = candidatas.get(i);
            celdas[coord[0]][coord[1]].setMina(true);
        }
    }
    
    public void calcularMinasAdyacentes(){
        for (int f = 0; f<this.filas;f++)
        {
            for (int c = 0 ; c<this.columnas;c++)
            {
                if(!celdas[f][c].esMina()){
                    celdas[f][c].setMinasAdyacentes(contarMinasAdyacentes(f,c));
                }
            }
        }
    }

    public int contarMinasAdyacentes(int f, int c)
    {
        int conteo = 0;
        for(int[] d : DIRECCIONES)
        {
            int nf = f + d[0];
            int nc = c + d[1];
            if(esCoordenadaValida(nf,nc) && celdas[nf][nc].esMina())
            {conteo++;}
        }
        return conteo;
    }

    public List<Celda> descubrirEnCascada(int f, int c)
    {
        List<Celda> modificadas = new ArrayList<>();
        if (!esCoordenadaValida(f, c) || celdas[f][c].estaRevelada() || celdas[f][c].tieneBandera()){
            return modificadas;
        }
        Queue<Celda> cola = new ArrayDeque<>();
        celdas[f][c].revelar();
        if (!celdas[f][c].esMina())
        {
            this.celdasReveladas ++;
        }
        modificadas.add(celdas[f][c]);
        cola.offer(celdas[f][c]); // agrega al final de la cola
        
        while (!cola.isEmpty()) {
            Celda actual = cola.poll(); //devuelve y elimina el primer elemento
            if (actual.getMinasAdyacentes() == 0 && !actual.esMina())
            {
                for(int[] d : DIRECCIONES)
                {
                    int nf = actual.getFila() + d[0];
                    int nc = actual.getColumna() + d[1];
                    if (esCoordenadaValida(nf, nc))
                    {
                        Celda vecina = celdas[nf][nc];
                        if(!vecina.estaRevelada() && !vecina.tieneBandera() && !vecina.esMina())
                        {
                            vecina.revelar();
                            this.celdasReveladas++;
                            modificadas.add(vecina);
                            cola.offer(vecina);
                        }
                    }
                }
            }
        }
        return modificadas;
    }

    public boolean esCoordenadaValida(int f, int c)
    {
        return f >= 0 && f < this.filas && c >= 0 && c<this.columnas; 
    }

    public boolean todasSegurasDescubiertas(){
        int tolaCeldas = this.filas * this.columnas;
        return celdasReveladas == (tolaCeldas - totalMinas);
    }

    public Celda getCelda(int fila, int columna)
    {
        return esCoordenadaValida(fila, columna) ? this.celdas[fila][columna] : null;
    }

    public int getFilas() {return this.filas;}
    public int getColumna() {return  this.columnas;}
    public int getTotalMinas() {return  this.totalMinas;}

    /*
    public void mostrarTablero()
    {
        for(int f = 0 ; f<this.filas ; f++)
        {
            for(int c = 0 ; c < this.columnas ; c++)
            {
                if (celdas[f][c].esMina())
                {
                    System.out.print("*");
                }
                else{System.out.print("o");}
                
            }
            System.out.println("");
        }
    }

    public void mostarcant(){
        System.out.println("======");
        for(int f = 0 ; f<this.filas ; f++)
        {
            for(int c = 0 ; c < this.columnas ; c++)
            {
                if (celdas[f][c].esMina())
                {
                    System.out.print("*");
                }
                else{System.out.print(celdas[f][c].getMinasAdyacentes());}
            }
            System.out.println("");
        }
    }

    public static void main(String[] args) {
        Tablero tab = new Tablero(4,8,12);
        tab.inicializar(3,2);
        tab.mostrarTablero();
        tab.mostarcant();
    }
    */
}
