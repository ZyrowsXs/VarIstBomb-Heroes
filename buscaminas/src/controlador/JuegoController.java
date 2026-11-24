package controlador;

import excepciones.PoderSinEnergiaException;
import modelo.*;
import patrones.command.*;
import persistencia.*;
import javax.swing.*;


public class JuegoController {
    private final JuegoModelo modelo;
    private final GestorComandos gestorCmd;
    private final IPersistenciaDAO dao;

    public JuegoController(JuegoModelo modelo, GestorComandos gestorCmd, IPersistenciaDAO dao){
        this.modelo = modelo;
        this.gestorCmd = gestorCmd;
        this.dao = dao;
    }

    public void onCeldaClick(int fila, int col){
        ICommand cmd = new DescubrirCeldaCommand(modelo,fila,col);
        gestorCmd.ejecutarComando(cmd);
    }

    public void onBanderaClick(int fila, int col){
        ICommand cmd = new MarcarBanderaCommand(modelo, fila, col);
        gestorCmd.ejecutarComando(cmd);
    }

    public void onActivarPoder(int fila, int col) throws PoderSinEnergiaException {
        ICommand cmd = new ActivarPoderCommand(modelo, fila, col);
        gestorCmd.ejecutarComando(cmd);
    }

    public void onDeshacer(){
        if (gestorCmd.puedeDeshacer()){
            gestorCmd.deshacer();
        }
        
    }

public void onRehacer() {
        if (gestorCmd.puedeRehacer()) {
            gestorCmd.rehacer();
        }
    }

    public void onCargarPartidaAsync(int idPartida, JProgressBar barra) {
        new CargarPartidaWorker(dao, idPartida, barra, dto -> {
            JOptionPane.showMessageDialog(null, "Partida cargada para jugador: " + dto.getJugador());
        }).execute();
    }
}