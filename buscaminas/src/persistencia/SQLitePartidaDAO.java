package persistencia;

import excepciones.PersistenciaException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación DAO sobre SQLite utilizando PreparedStatement y try-with-resources.
 */
public class SQLitePartidaDAO implements IPersistenciaDAO {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final String jdbcUrl;

    public SQLitePartidaDAO() throws PersistenciaException {
        this("buscaminas.db");
    }

    public SQLitePartidaDAO(Path dbPath) throws PersistenciaException {
        this(dbPath != null ? dbPath.toString() : null);
    }

    public SQLitePartidaDAO(String dbPath) throws PersistenciaException {
        if (dbPath == null || dbPath.isBlank()) {
            throw new PersistenciaException("La ruta de la base de datos SQLite no puede estar vacía.");
        }
        Path path = Paths.get(dbPath);
        Path padre = path.getParent();
        if (padre != null) {
            try {
                Files.createDirectories(padre);
            } catch (IOException e) {
                throw new PersistenciaException("No se pudo crear el directorio para SQLite: " + padre, e);
            }
        }
        this.jdbcUrl = "jdbc:sqlite:" + dbPath;
        inicializarBaseDatos();
    }

    public final void inicializarBaseDatos() throws PersistenciaException {
        String sqlJugadores = "CREATE TABLE IF NOT EXISTS jugadores ("
                + "id_jugador INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "apodo TEXT NOT NULL UNIQUE, "
                + "partidas_jugadas INTEGER DEFAULT 0, "
                + "partidas_ganadas INTEGER DEFAULT 0"
                + ")";

        String sqlPartidas = "CREATE TABLE IF NOT EXISTS partidas ("
                + "id_partida INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_jugador INTEGER NOT NULL, "
                + "heroe_utilizado TEXT NOT NULL, "
                + "dificultad TEXT NOT NULL, "
                + "tiempo_segundos INTEGER NOT NULL, "
                + "celdas_despejadas INTEGER NOT NULL, "
                + "resultado TEXT CHECK(resultado IN ('VICTORIA', 'DERROTA')), "
                + "fecha_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY (id_jugador) REFERENCES jugadores(id_jugador)"
                + ")";

        String sqlRanking = "CREATE TABLE IF NOT EXISTS ranking_mejores_tiempos ("
                + "id_record INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "jugador TEXT NOT NULL, "
                + "dificultad TEXT NOT NULL, "
                + "tiempo_segundos INTEGER NOT NULL, "
                + "heroe TEXT NOT NULL, "
                + "fecha TEXT NOT NULL"
                + ")";

        try (Connection conn = obtenerConexion();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlJugadores);
            stmt.execute(sqlPartidas);
            stmt.execute(sqlRanking);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al inicializar la base de datos SQLite.", e);
        }
    }

    @Override
    public void registrarPartida(PartidaDTO dto) throws PersistenciaException {
        if (dto == null) {
            throw new PersistenciaException("La partida a registrar no puede ser nula.");
        }
        if (dto.getJugador() == null || dto.getJugador().isBlank()) {
            throw new PersistenciaException("El nombre del jugador es obligatorio.");
        }
        if (dto.getFecha() == null || dto.getFecha().isBlank()) {
            dto.setFecha(LocalDateTime.now().format(FORMATO_FECHA));
        }

        String sqlInsertJugador = "INSERT OR IGNORE INTO jugadores (apodo, partidas_jugadas, partidas_ganadas) VALUES (?, 0, 0)";
        String sqlSelectJugador = "SELECT id_jugador FROM jugadores WHERE apodo = ?";
        String sqlUpdateJugador = "UPDATE jugadores SET partidas_jugadas = partidas_jugadas + 1, "
                + "partidas_ganadas = partidas_ganadas + ? WHERE id_jugador = ?";
        String sqlInsertPartida = "INSERT INTO partidas "
                + "(id_jugador, heroe_utilizado, dificultad, tiempo_segundos, celdas_despejadas, resultado) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlInsertRanking = "INSERT INTO ranking_mejores_tiempos "
                + "(jugador, dificultad, tiempo_segundos, heroe, fecha) VALUES (?, ?, ?, ?, ?)";

        boolean esVictoria = "VICTORIA".equalsIgnoreCase(dto.getResultado());

        try (Connection conn = obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psInsJug = conn.prepareStatement(sqlInsertJugador)) {
                    psInsJug.setString(1, dto.getJugador());
                    psInsJug.executeUpdate();
                }

                int idJugador;
                try (PreparedStatement psSelJug = conn.prepareStatement(sqlSelectJugador)) {
                    psSelJug.setString(1, dto.getJugador());
                    try (ResultSet rs = psSelJug.executeQuery()) {
                        if (!rs.next()) {
                            throw new PersistenciaException("No se pudo recuperar id_jugador para " + dto.getJugador());
                        }
                        idJugador = rs.getInt("id_jugador");
                    }
                }
                dto.setIdJugador(idJugador);

                try (PreparedStatement psUpdJug = conn.prepareStatement(sqlUpdateJugador)) {
                    psUpdJug.setInt(1, esVictoria ? 1 : 0);
                    psUpdJug.setInt(2, idJugador);
                    psUpdJug.executeUpdate();
                }

                try (PreparedStatement psInsPar = conn.prepareStatement(sqlInsertPartida, Statement.RETURN_GENERATED_KEYS)) {
                    psInsPar.setInt(1, idJugador);
                    psInsPar.setString(2, dto.getHeroe());
                    psInsPar.setString(3, dto.getDificultad());
                    psInsPar.setInt(4, dto.getTiempoSegundos());
                    psInsPar.setInt(5, dto.getCeldasDespejadas());
                    psInsPar.setString(6, dto.getResultado());
                    psInsPar.executeUpdate();

                    try (ResultSet keys = psInsPar.getGeneratedKeys()) {
                        if (keys.next()) {
                            dto.setIdPartida(keys.getInt(1));
                        }
                    }
                }

                if (esVictoria) {
                    try (PreparedStatement psInsRank = conn.prepareStatement(sqlInsertRanking)) {
                        psInsRank.setString(1, dto.getJugador());
                        psInsRank.setString(2, dto.getDificultad());
                        psInsRank.setInt(3, dto.getTiempoSegundos());
                        psInsRank.setString(4, dto.getHeroe());
                        psInsRank.setString(5, dto.getFecha());
                        psInsRank.executeUpdate();
                    }
                }

                conn.commit();
            } catch (SQLException | PersistenciaException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar partida en SQLite.", e);
        }
    }

    @Override
    public PartidaDTO cargarPartida(int idPartida) throws PersistenciaException {
        String sql = "SELECT p.id_partida, p.id_jugador, j.apodo, p.heroe_utilizado, p.dificultad, "
                + "p.tiempo_segundos, p.celdas_despejadas, p.resultado, p.fecha_hora "
                + "FROM partidas p JOIN jugadores j ON p.id_jugador = j.id_jugador "
                + "WHERE p.id_partida = ?";

        try (Connection conn = obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPartida);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPartida(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al cargar partida " + idPartida + " desde SQLite.", e);
        }
    }

    @Override
    public List<PartidaDTO> listarPartidas() throws PersistenciaException {
        String sql = "SELECT p.id_partida, p.id_jugador, j.apodo, p.heroe_utilizado, p.dificultad, "
                + "p.tiempo_segundos, p.celdas_despejadas, p.resultado, p.fecha_hora "
                + "FROM partidas p JOIN jugadores j ON p.id_jugador = j.id_jugador "
                + "ORDER BY p.id_partida DESC";

        List<PartidaDTO> lista = new ArrayList<>();
        try (Connection conn = obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearPartida(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar partidas desde SQLite.", e);
        }
    }

    @Override
    public List<RegistroRanking> obtenerTopRecords(String dificultad) throws PersistenciaException {
        return obtenerTopRecords(dificultad, 0);
    }

    @Override
    public List<RegistroRanking> obtenerTopRecords(String dificultad, int limite) throws PersistenciaException {
        boolean filtrar = dificultad != null && !dificultad.isBlank();
        boolean conLimite = limite > 0;
        String sql = "SELECT id_record, jugador, dificultad, tiempo_segundos, heroe, fecha "
                + "FROM ranking_mejores_tiempos"
                + (filtrar ? " WHERE dificultad = ?" : "")
                + " ORDER BY tiempo_segundos ASC"
                + (conLimite ? " LIMIT ?" : "");

        List<RegistroRanking> records = new ArrayList<>();
        try (Connection conn = obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            if (filtrar) {
                ps.setString(idx++, dificultad);
            }
            if (conLimite) {
                ps.setInt(idx, limite);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(new RegistroRanking(
                            rs.getInt("id_record"),
                            rs.getString("jugador"),
                            rs.getString("dificultad"),
                            rs.getInt("tiempo_segundos"),
                            rs.getString("heroe"),
                            rs.getString("fecha")
                    ));
                }
            }
            return records;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar ranking en SQLite.", e);
        }
    }

    @Override
    public void exportarRankingCSV(Path destino) throws PersistenciaException {
        ArchivoSerializadoDAO.escribirCsvRanking(destino, obtenerTopRecords(null));
    }

    @Override
    public List<RegistroRanking> importarDeCSV(Path origen) throws PersistenciaException {
        return ArchivoSerializadoDAO.leerCsvRanking(origen);
    }

    private Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    private PartidaDTO mapearPartida(ResultSet rs) throws SQLException {
        PartidaDTO dto = new PartidaDTO();
        dto.setIdPartida(rs.getInt("id_partida"));
        dto.setIdJugador(rs.getInt("id_jugador"));
        dto.setJugador(rs.getString("apodo"));
        dto.setHeroe(rs.getString("heroe_utilizado"));
        dto.setDificultad(rs.getString("dificultad"));
        dto.setTiempoSegundos(rs.getInt("tiempo_segundos"));
        dto.setCeldasDespejadas(rs.getInt("celdas_despejadas"));
        dto.setResultado(rs.getString("resultado"));
        dto.setFecha(rs.getString("fecha_hora"));
        return dto;
    }
}
