package patrones.strategy;

public class DificultadExperto extends DificultadBase {
    @Override public int getFilas() { return 16; }
    @Override public int getColumnas() { return 30; }
    @Override public int getTotalMinas() { return 99; }
    @Override public String getNombre() { return "Experto"; }
}
