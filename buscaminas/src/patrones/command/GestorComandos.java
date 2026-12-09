package patrones.command;

import java.util.ArrayDeque;
import java.util.Deque;

public class GestorComandos {
    private static final int MAX_HISTORIAL = 100;
    private final Deque<ICommand> pilaDeshacer = new ArrayDeque<>();
    private final Deque<ICommand> pilaRehacer = new ArrayDeque<>();

    public void ejecutarComando(ICommand cmd) {
        cmd.ejecutar();
        if (pilaDeshacer.size() >= MAX_HISTORIAL) {
            pilaDeshacer.removeLast();
        }
        pilaDeshacer.push(cmd);
        pilaRehacer.clear();
    }

    public boolean deshacer() {
        if (!pilaDeshacer.isEmpty()) {
            ICommand cmd = pilaDeshacer.pop();
            cmd.deshacer();
            pilaRehacer.push(cmd);
            return true;
        }
        return false;
    }

    public boolean rehacer() {

        if (!pilaRehacer.isEmpty()) {
            ICommand cmd = pilaRehacer.pop();
            cmd.ejecutar();
            pilaDeshacer.push(cmd);
            return true;
        }
        return false;
    }

    public boolean puedeDeshacer() { return !pilaDeshacer.isEmpty(); }
    public boolean puedeRehacer() { return !pilaRehacer.isEmpty(); }

    public void limpiar() {
        pilaDeshacer.clear();
        pilaRehacer.clear();
    }
}
