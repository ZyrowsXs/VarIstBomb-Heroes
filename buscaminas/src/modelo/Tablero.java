package modelo;

import patrones.strategy.IDificultadStrategy;
import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class Tablero implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int[][] DIRECCIONES = {
        {-1, -1}, {-1, 0}, {-1, 1},
        { 0, -1},          { 0, 1},
        { 1, -1}, { 1, 0}, { 1, 1}
    };

    private final int filas;
    private final int columnas;
    private final int totalMinas;
    private final Celda[][] celdas;
    private int celdasReveladas;
    private int minasDesactivadas;

    public Tablero(int filas, int columnas, int totalMinas) {
        this.filas = filas;
        this.columnas = columnas;
        this.totalMinas = totalMinas;
        this.celdas = new Celda[filas][columnas];
        this.celdasReveladas = 0;
        this.minasDesactivadas = 0;
        crearCeldasVacias();
    }

    private void crearCeldasVacias() {
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                celdas[f][c] = new Celda(f, c);
            }
        }
    }

    public void inicializar(IDificultadStrategy estrategia, int primerClicF, int primerClicC) {

    estrategia.distribuirMinas(this, primerClicF, primerClicC);
    calcularMinasAdyacentes();
}

public void calcularMinasAdyacentes() {
    for (int f = 0; f < filas; f++) {
        for (int c = 0; c < columnas; c++) {
            if (!celdas[f][c].esMina()) {
                celdas[f][c].setMinasAdyacentes(contarMinasAdyacentes(f, c));
            } else {
                celdas[f][c].setMinasAdyacentes(-1);
            }
        }
    }
}

public int contarMinasAdyacentes(int f, int c) {
    int conteo = 0;
    for (int[] d : DIRECCIONES) {
        int nf = f + d[0];
        int nc = c + d[1];
        if (esCoordenadaValida(nf, nc) && celdas[nf][nc].esMina()) {
            conteo++;
        }
    }
    return conteo;
}

public List<Celda> descubrirEnCascada(int f, int c) {
    List<Celda> modificadas = new ArrayList<>();
    if (!esCoordenadaValida(f, c) || celdas[f][c].estaRevelada() || celdas[f][c].tieneBandera()) {
        return modificadas;
    }

    Queue<Celda> cola = new ArrayDeque<>();
    if (celdas[f][c].revelar()) {
        celdasReveladas++;
        modificadas.add(celdas[f][c]);
        cola.offer(celdas[f][c]);
    }

    while (!cola.isEmpty()) {
        Celda actual = cola.poll();
        if (actual.getMinasAdyacentes() == 0 && !actual.esMina()) {
            for (int[] d : DIRECCIONES) {
                int nf = actual.getFila() + d[0];
                int nc = actual.getColumna() + d[1];
                if (esCoordenadaValida(nf, nc)) {
                    Celda vecina = celdas[nf][nc];
                    if (!vecina.estaRevelada() && !vecina.tieneBandera() && !vecina.esMina()) {
                        if (vecina.revelar()) {
                            celdasReveladas++;
                            modificadas.add(vecina);
                            cola.offer(vecina);
                        }
                    }
                }
            }
        }
    }
    return modificadas;
}

public void ocultarCeldas(List<Celda> celdasAOcultar) {
    for (Celda c : celdasAOcultar) {
        if (c.estaRevelada()) {
            c.ocultar();
            celdasReveladas = Math.max(0, celdasReveladas - 1);

            }
        }
    }

    public void registrarMinaDesactivada() {
        minasDesactivadas++;
    }

    public void revertirMinaDesactivada() {
        minasDesactivadas = Math.max(0, minasDesactivadas - 1);
    }

    public boolean esCoordenadaValida(int f, int c) {
        return f >= 0 && f < filas && c >= 0 && c < columnas;
    }

    public boolean todasSegurasDescubiertas() {
        int minasActivas = totalMinas - minasDesactivadas;
        int segurasEsperadas = (filas * columnas) - minasActivas;
        return celdasReveladas >= segurasEsperadas;
    }

    public Celda getCelda(int f, int c) {
        return esCoordenadaValida(f, c) ? celdas[f][c] : null;
    }

    public int getFilas() { return filas; }
    public int getColumnas() { return columnas; }
    public int getTotalMinas() { return totalMinas; }
    public int getCeldasReveladas() { return celdasReveladas; }
    public int getMinasActivas() { return totalMinas - minasDesactivadas; }
}
