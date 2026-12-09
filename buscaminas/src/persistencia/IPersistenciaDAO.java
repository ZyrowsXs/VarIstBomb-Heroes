package persistencia;

import excepciones.PersistenciaException;
import java.util.List;

public interface IPersistenciaDAO {
    void registrarPartida(PartidaDTO partida) throws PersistenciaException;
    PartidaDTO cargarPartida(int idPartida) throws PersistenciaException;
    List<RegistroRanking> obtenerHistorialCompleto() throws PersistenciaException;
    List<RegistroRanking> obtenerTopRecords(String dificultad, int limite) throws PersistenciaException;
}
