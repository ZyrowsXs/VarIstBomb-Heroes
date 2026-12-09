package patrones.strategy;

public class DificultadPrincipiante extends DificultadBase {
    @Override public int getFilas() { return 8; }
    @Override public int getColumnas() { return 8; }
    @Override public int getTotalMinas() { return 10; }
    @Override public String getNombre() { return "Principiante"; }
}
