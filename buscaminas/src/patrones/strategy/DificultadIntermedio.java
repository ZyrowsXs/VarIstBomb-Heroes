package patrones.strategy;

public class DificultadIntermedio extends DificultadBase {
    @Override public int getFilas() { return 16; }
    @Override public int getColumnas() { return 16; }
    @Override public int getTotalMinas() { return 40; }
    @Override public String getNombre() { return "Intermedio"; }
}
