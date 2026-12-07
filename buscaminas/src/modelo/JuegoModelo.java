package modelo;                                                                                                                                                 

import excepciones.CeldaYaReveladaException;
import excepciones.PartidaFinalizadaException;
import patrones.observer.EventoJuego;
import patrones.observer.IObservable;
import patrones.observer.IObserver;                                                                                                                             
import patrones.observer.TipoEventoJuego;                                                                                                                       
import patrones.strategy.IDificultadStrategy;                                                                                                                   

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;                                                                                                                                          

public class JuegoModelo implements IObservable {

    private Tablero tablero;
    private Heroe heroe;                                                                                                                                        
    private EstadoJuego estado;                                                                                                                                 
    private IDificultadStrategy dificultad;                                                                                                                     
    private final List<IObserver> observadores;                                                                                                                 
    private int tiempoSegundos;                                                                                                                                 
    private int minasRestantes;
    private boolean partidaIniciada;

    public JuegoModelo(IDificultadStrategy dificultad, Heroe heroe) {                                                                                           
        this.observadores = new ArrayList<>();                                                                                                                  
        this.dificultad = dificultad;
        this.heroe = heroe;
        reiniciarPartida();
    }

    public void reiniciarPartida() {
        this.tablero = new Tablero(dificultad.getFilas(), dificultad.getColumnas(), dificultad.getTotalMinas());                                                
        this.estado = EstadoJuego.NO_INICIADO;                                                                                                                  
        this.tiempoSegundos = 0;
        this.minasRestantes = dificultad.getTotalMinas();                                                                                                       
        this.partidaIniciada = false;
        this.heroe.recargarEnergia(heroe.getEnergiaMaxima());
        this.heroe.restaurarEscudo(heroe.getNombre().contains("Zapador"));
        notificarObservadores(new EventoJuego(TipoEventoJuego.PARTIDA_REINICIADA, "Partida lista.", tablero));
    }

    public List<Celda> descubrirCelda(int f, int c) {                                                                                                           
        if (estado == EstadoJuego.VICTORIA || estado == EstadoJuego.DERROTA) {                                                                                  
            throw new PartidaFinalizadaException(estado.name());
        }
        if (!partidaIniciada) {
            tablero.inicializar(dificultad, f, c);
            partidaIniciada = true;                                                                                                                             
            estado = EstadoJuego.EN_PROGRESO;                                                                                                                   
            notificarObservadores(new EventoJuego(TipoEventoJuego.PARTIDA_INICIADA, "Partida en curso.", null));
        }                                                                                                                                                       
                                                                                                                                                                
        Celda objetivo = tablero.getCelda(f, c);                                                                                                                
        if (objetivo == null) {                                                                                                                                 
            return Collections.emptyList();                                                                                                                     
        }                                                                                                                                                       
        if (objetivo.estaRevelada()) {                                                                                                                          
            throw new CeldaYaReveladaException(f, c);                                                                                                           
        }                                                                                                                                                       
        if (objetivo.tieneBandera()) {                                                                                                                          
            return Collections.emptyList();                                                                                                                     
        }                                                                                                                                                       
                                                                                                                                                                
        if (objetivo.esMina()) {                                                                                                                                
            if (heroe.consumirEscudo()) {                                                                                                                       
                objetivo.desactivarMina();                                                                                                                      
                tablero.registrarMinaDesactivada();                                                                                                             
                tablero.calcularMinasAdyacentes();                                                                                                              
                minasRestantes = Math.max(0, minasRestantes - 1);                                                                                               
                List<Celda> revEscudo = tablero.descubrirEnCascada(f, c);                                                                                       
                notificarObservadores(new EventoJuego(TipoEventoJuego.ENERGIA_ACTUALIZADA,                                                                      
                        "Traje Antiexplosivos absorbio la detonacion!", revEscudo));                                                                            
                verificarVictoria();                                                                                                                            
                return revEscudo;                                                                                                                               
            } else {                                                                                                                                            
                objetivo.revelar();                                                                                                                             
                estado = EstadoJuego.DERROTA;                                                                                                                   
                notificarObservadores(new EventoJuego(TipoEventoJuego.PARTIDA_PERDIDA,                                                                          
                        "Detonaste una mina en (" + f + ", " + c + ").", objetivo));                                                                            
                return List.of(objetivo);                                                                                                                       
            }                                                                                                                                                   
        }                                                                                                                                                       
                                                                                                                                                                
        List<Celda> reveladas = tablero.descubrirEnCascada(f, c);                                                                                               
        heroe.recargarEnergia(reveladas.size() * 2);                                                                                                            
        notificarObservadores(new EventoJuego(TipoEventoJuego.ENERGIA_ACTUALIZADA, "Energia recargada", heroe));                                                
                                                                                                                                                                
        if (!verificarVictoria()) {                                                                                                                             
            notificarObservadores(new EventoJuego(TipoEventoJuego.CELDA_REVELADA,                                                                               
                    "Celdas descubiertas: " + reveladas.size(), reveladas));                                                                                    
        }                                                                                                                                                       
        return reveladas;                                                                                                                                       
    }                                                                                                                                                           
                                                                                                                                                                
    public Celda.Marca alternarBandera(int f, int c) {                                                                                                          
        if (estado == EstadoJuego.VICTORIA || estado == EstadoJuego.DERROTA) {                                                                                  
            throw new PartidaFinalizadaException(estado.name());                                                                                                
        }                                                                                                                                                       
        Celda celda = tablero.getCelda(f, c);                                                                                                                   
        if (celda == null || celda.estaRevelada()) {                                                                                                            
            return null;                                                                                                                                        
        }                                                                                                                                                       
        Celda.Marca previa = celda.getMarca();                                                                                                                  
        celda.alternarMarca();                                                                                                                                  
        Celda.Marca nueva = celda.getMarca();                                                                                                                   
                                                                                                                                                                
        if (previa != Celda.Marca.BANDERA && nueva == Celda.Marca.BANDERA) {                                                                                    
            minasRestantes--;                                                                                                                                   
            if (celda.esMina() && heroe.getNombre().contains("Explorador")) {                                                                                   
                heroe.recargarEnergia(10);                                                                                                                      
            }                                                                                                                                                   
        } else if (previa == Celda.Marca.BANDERA && nueva != Celda.Marca.BANDERA) {                                                                             
            minasRestantes++;                                                                                                                                   
        }                                                                                                                                                       
                                                                                                                                                                
        notificarObservadores(new EventoJuego(TipoEventoJuego.BANDERA_CAMBIADA, "Marca actualizada.", celda));                                                  
        return nueva;                                                                                                                                           
    }                                                                                                                                                           
                                                                                                                                                                
    public ResultadoPoder activarPoderHeroe(int f, int c) {                                                                                                     
        if (estado == EstadoJuego.VICTORIA || estado == EstadoJuego.DERROTA) {                                                                                  
            throw new PartidaFinalizadaException(estado.name());                                                                                                
        }                                                                                                                                                       
        if (!partidaIniciada) {                                                                                                                                 
            tablero.inicializar(dificultad, f, c);                                                                                                              
            partidaIniciada = true;                                                                                                                             
            estado = EstadoJuego.EN_PROGRESO;                                                                                                                   
        }                                                                                                                                                       
        ResultadoPoder resultado = heroe.ejecutarPoder(tablero, f, c);                                                                                          
        if (resultado.isExito()) {                                                                                                                              
            if (heroe.getNombre().contains("Zapador") && !resultado.getCeldasAfectadas().isEmpty()) {                                                           
                minasRestantes = contarMinasSinBandera();                                                                                                       
            }                                                                                                                                                   
            notificarObservadores(new EventoJuego(TipoEventoJuego.PODER_ACTIVADO, resultado.getMensaje(), resultado));                                          
            notificarObservadores(new EventoJuego(TipoEventoJuego.ENERGIA_ACTUALIZADA, "Energia consumida", heroe));                                            
            verificarVictoria();                                                                                                                                
        }                                                                                                                                                       
        return resultado;                                                                                                                                       
    }                                                                                                                                                           
                                                                                                                                                                
    private int contarMinasSinBandera() {                                                                                                                       
        int banderas = 0;                                                                                                                                       
        for (int f = 0; f < tablero.getFilas(); f++) {                                                                                                          
            for (int c = 0; c < tablero.getColumnas(); c++) {                                                                                                   
                if (tablero.getCelda(f, c).tieneBandera()) {                                                                                                    
                    banderas++;                                                                                                                                 
                }                                                                                                                                               
            }                                                                                                                                                   
        }                                                                                                                                                       
        return tablero.getMinasActivas() - banderas;                                                                                                            
    }                                                                                                                                                           
                                                                                                                                                                
    private boolean verificarVictoria() {                                                                                                                       
        if (tablero.todasSegurasDescubiertas()) {                                                                                                               
            estado = EstadoJuego.VICTORIA;                                                                                                                      
            notificarObservadores(new EventoJuego(TipoEventoJuego.PARTIDA_GANADA,                                                                               
                    "Has ganado en " + tiempoSegundos + " segundos!", null));                                                                                   
            return true;                                                                                                                                        
        }                                                                                                                                                       
        return false;                                                                                                                                           
    }                                                                                                                                                           
                                                                                                                                                                
    public void revertirDescubrimiento(List<Celda> celdasAOcultar, int energiaARestar) {                                                                        
        if (celdasAOcultar != null) {                                                                                                                           
            tablero.ocultarCeldas(celdasAOcultar);                                                                                                              
        }                                                                                                                                                       
        heroe.consumirEnergia(energiaARestar);                                                                                                                  
        if (estado == EstadoJuego.DERROTA || estado == EstadoJuego.VICTORIA) {                                                                                  
            estado = EstadoJuego.EN_PROGRESO;                                                                                                                   
        }                                                                                                                                                       
        notificarObservadores(new EventoJuego(TipoEventoJuego.DESHACER_REALIZADO, "Jugada revertida.",                                                          
                celdasAOcultar));                                                                                                                               
    }                                                                                                                                                           
                                                                                                                                                                
    public void restaurarMarcaCelda(int f, int c, Celda.Marca marcaAnterior) {                                                                                  
        Celda celda = tablero.getCelda(f, c);                                                                                                                   
        if (celda != null && !celda.estaRevelada()) {                                                                                                           
            Celda.Marca actual = celda.getMarca();                                                                                                              
            celda.setMarca(marcaAnterior);                                                                                                                      
            if (actual == Celda.Marca.BANDERA && marcaAnterior != Celda.Marca.BANDERA) {                                                                        
                minasRestantes++;                                                                                                                               
            } else if (actual != Celda.Marca.BANDERA && marcaAnterior == Celda.Marca.BANDERA) {                                                                 
                minasRestantes--;                                                                                                                               
            }                                                                                                                                                   
            notificarObservadores(new EventoJuego(TipoEventoJuego.DESHACER_REALIZADO, "Bandera revertida.", celda));                                            
        }                                                                                                                                                       
    }                                                                                                                                                           
                                                                                                                                                                
    public void incrementarTiempo() {                                                                                                                           
        if (estado == EstadoJuego.EN_PROGRESO) {                                                                                                                
            tiempoSegundos++;                                                                                                                                   
            notificarObservadores(new EventoJuego(TipoEventoJuego.TIEMPO_ACTUALIZADO, "Tick", tiempoSegundos));                                                 
        }                                                                                                                                                       
    }                                                                                                                                                           
                                                                                                                                                                
    public void setDificultad(IDificultadStrategy dificultad) {                                                                                                 
        this.dificultad = dificultad;                                                                                                                           
        reiniciarPartida();                                                                                                                                     
    }                                                                                                                                                           
                                                                                                                                                                
    public void setHeroe(Heroe heroe) {                                                                                                                         
        this.heroe = heroe;                                                                                                                                     
        reiniciarPartida();                                                                                                                                     
    }                                                                                                                                                           
                                                                                                                                                                
    @Override                                                                                                                                                   
    public void registrarObservador(IObserver obs) {                                                                                                            
        if (obs != null && !observadores.contains(obs)) {                                                                                                       
            observadores.add(obs);                                                                                                                              
        }                                                                                                                                                       
    }                                                                                                                                                           
                                                                                                                                                                
    @Override                                                                                                                                                   
    public void removerObservador(IObserver obs) {                                                                                                              
        observadores.remove(obs);                                                                                                                               
    }                                                                                                                                                           
                                                                                                                                                                
    @Override                                                                                                                                                   
    public void notificarObservadores(EventoJuego evento) {                                                                                                     
        for (IObserver obs : new ArrayList<>(observadores)) {                                                                                                   
            obs.actualizar(evento);                                                                                                                             
        }                                                                                                                                                       
    }                                                                                                                                                           
                                                                                                                                                                
    public Tablero getTablero() { return tablero; }                                                                                                             
    public Heroe getHeroe() { return heroe; }                                                                                                                   
    public EstadoJuego getEstado() { return estado; }                                                                                                           
    public IDificultadStrategy getDificultad() { return dificultad; }                                                                                           
    public int getTiempoSegundos() { return tiempoSegundos; }                                                                                                   
    public int getMinasRestantes() { return minasRestantes; }                                                                                                   
}  