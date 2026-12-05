package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import excepciones.CeldaYaReveladaException;
import excepciones.PartidaFinalizadaException;
import patrones.observer.EventoJuego;
import patrones.observer.IObservable;
import patrones.observer.IObserver;
import patrones.observer.TipoEventoJuego;
import patrones.strategy.IDificultadStrategy;

public class JuegoModelo implements IObservable {

    private Tablero tablero;
    private Heroe heroe;
    private EstadoJuego estado;
    private IDificultadStrategy dificultad;
    private List<IObserver> observadores;
    private int tiempoSegundos;
    private int minasRestantes;
    private boolean partidaInciada;

    public JuegoModelo (IDificultadStrategy dificultad, Heroe heroe)
    {
        this.observadores = new ArrayList<>();
        this.dificultad = dificultad;
        this.heroe = heroe;
        reiniciarPartida();
    }

    public void reiniciarPartida()
    {
        this.tablero = new Tablero(dificultad.getFilas(), dificultad.getColumnas(), dificultad.getTotalMinas());
        this.estado = EstadoJuego.NO_INICIADO;
        this.tiempoSegundos = 0;
        this.minasRestantes = dificultad.getTotalMinas();
        this.partidaInciada = false;
        this.heroe.recargarEnergia(heroe.getEnergiaMaxima());
        this.heroe.restaudarEscudo(heroe.getNombre().contains("Zapador"));
        notificarObservadores(new  EventoJuego(TipoEventoJuego.PARTIDA_REINICIADA,"Partida Lista",null));
    }

    public List<Celda> descubirCelda(int f, int c){
        if(estado == EstadoJuego.VICTORIA || estado == EstadoJuego.DERROTA)
        {
            throw new PartidaFinalizadaException(estado.name());
        }

        if(!partidaInciada){
            tablero.inicializar(f, c);
            partidaInciada = true;
            estado = EstadoJuego.EN_PROGRESO;
            notificarObservadores(new EventoJuego(TipoEventoJuego.PARTIDA_INICIADA, "Partida en curso",null));
        }
        Celda objetivo = tablero.getCelda(f, c);
        if(objetivo == null)
        {
            return Collections.emptyList();
        }
        if(objetivo.estaRevelada())
        {
            throw new CeldaYaReveladaException(f, c);
        }
        if(objetivo.tieneBandera())
        {
            return Collections.emptyList();
        }

        if (objetivo.esMina()){
            if (heroe.consumirEscudo()){
                objetivo.desactivarMina();
                tablero.registrarMinaDesactivada();
                tablero.calcularMinasAdyacentes();
                minasRestantes = Math.max(0,minasRestantes-1);
                List<Celda> revEscudo = tablero.descubrirEnCascada(f, c);
                notificarObservadores(new EventoJuego(TipoEventoJuego.ENERGIA_ACTUALIZADA, "¡Escudo absorbio la explosion!", heroe));
                verificarVictoria();
                return revEscudo;
            }
            else{
                objetivo.revelar();
                estado = EstadoJuego.DERROTA;
                notificarObservadores(new EventoJuego(TipoEventoJuego.PARTIDA_PERDIDA,"Detonaste una mina en (" + f + ", " + c + ").", objetivo));
                return List.of(objetivo);
            }
        }
    }

    public Celda.Marca alternarBandera(int f, int c){
        if (estado == EstadoJuego.VICTORIA || estado == EstadoJuego.DERROTA) {
            throw new PartidaFinalizadaException(estado.name());
        }
        Celda celda = tablero.getCelda(f, c);
        if (celda == null || celda.estaRevelada()){
            return null;
        }
        Celda.Marca previa = celda.getMarca();
        celda.alternarMarca();
        Celda.Marca nueva = celda.getMarca();
        if(previa != Celda.Marca.BANDERA && nueva == Celda.Marca.BANDERA)
        {
            minasRestantes--;
            if (celda.esMina() && heroe.getNombre().contains("Explorador"))
            {
                heroe.recargarEnergia(10);
            }
        }else if (previa == Celda.Marca.BANDERA && nueva != Celda.Marca.BANDERA)
        {
            minasRestantes++;
        }
        notificarObservadores(new EventoJuego(TipoEventoJuego.BANDERA_CAMBIADA, "Marca actualizada.", celda));
        return nueva;
    }

    public ResultadoPoder activarPoderHeroe(int f, int c)
    {
        if (estado == EstadoJuego.VICTORIA || estado == EstadoJuego.DERROTA)
        {
            throw new PartidaFinalizadaException(estado.name());
        }
        if (!partidaInciada){
            tablero.inicializar(dificultad,f, c);
        }
    }
    
    // IMPLEMENTACION DE LOS METODOS IOBSERVABLE
    @Override 
    public void registrarObservador(IObserver obs)
    {
        this.observadores.add(obs);
    }
    @Override 
    public void removerObservador(IObserver obs)
    {   
        this.observadores.remove(obs);
    }
    @Override 
    public void notificarObservadores(EventoJuego eventoJuego)
    {
        for(IObserver obs : observadores)
        {
            obs.actualizar(eventoJuego);
        }
    }
    
    public Tablero getTablero() { return tablero; }
    public Heroe getHeroe() { return heroe; }
    public EstadoJuego getEstado() { return estado; }
    public IDificultadStrategy getDificultad() { return dificultad; }
    public int getTiempoSegundos() { return tiempoSegundos; }
    public int getMinasRestantes() { return minasRestantes; }
}