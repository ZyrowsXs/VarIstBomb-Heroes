package persistencia;

import excepciones.PersistenciaException;
import java.nio.file.Path;
import java.util.List;

/**
 * Contrato DAO para persistencia de partidas y ranking.
 */
public interface IPersistenciaDAO {
    void registrarPartida(PartidaDTO dto) throws PersistenciaException;

    PartidaDTO cargarPartida(int idPartida) throws PersistenciaException;

    List<PartidaDTO> listarPartidas() throws PersistenciaException;

    List<RegistroRanking> obtenerTopRecords(String dificultad) throws PersistenciaException;

    List<RegistroRanking> obtenerTopRecords(String dificultad, int limite) throws PersistenciaException;

    void exportarRankingCSV(Path destino) throws PersistenciaException;

    List<RegistroRanking> importarDeCSV(Path origen) throws PersistenciaException;
}
