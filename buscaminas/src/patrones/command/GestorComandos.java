package patrones.command;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * Invocador del patrón Command con soporte de Undo/Redo y registro de auditoría.
 */
public class GestorComandos {
    public static final int MAX_HISTORIAL = 100;

    private final Deque<ICommand> pilaDeshacer;
    private final Deque<ICommand> pilaRehacer;
    private final List<String> historialAuditoria;

    public GestorComandos() {
        this.pilaDeshacer = new ArrayDeque<>();
        this.pilaRehacer = new ArrayDeque<>();
        this.historialAuditoria = new ArrayList<>();
    }

    public void ejecutarComando(ICommand cmd) {
        if (cmd == null) {
            return;
        }
        cmd.ejecutar();
        pilaDeshacer.push(cmd);
        if (pilaDeshacer.size() > MAX_HISTORIAL) {
            pilaDeshacer.removeLast();
        }
        pilaRehacer.clear();
        historialAuditoria.add("[EJECUTAR] " + cmd.getDescripcion());
    }

    public boolean deshacer() {
        if (!puedeDeshacer()) {
            return false;
        }
        ICommand cmd = pilaDeshacer.pop();
        cmd.deshacer();
        pilaRehacer.push(cmd);
        historialAuditoria.add("[DESHACER] " + cmd.getDescripcion());
        return true;
    }

    public boolean rehacer() {
        if (!puedeRehacer()) {
            return false;
        }
        ICommand cmd = pilaRehacer.pop();
        cmd.ejecutar();
        pilaDeshacer.push(cmd);
        if (pilaDeshacer.size() > MAX_HISTORIAL) {
            pilaDeshacer.removeLast();
        }
        historialAuditoria.add("[REHACER] " + cmd.getDescripcion());
        return true;
    }

    public boolean puedeDeshacer() {
        return !pilaDeshacer.isEmpty();
    }

    public boolean puedeRehacer() {
        return !pilaRehacer.isEmpty();
    }

    public void limpiar() {
        pilaDeshacer.clear();
        pilaRehacer.clear();
        historialAuditoria.clear();
    }

    public List<String> getHistorialAuditoria() {
        return Collections.unmodifiableList(new ArrayList<>(historialAuditoria));
    }
}
