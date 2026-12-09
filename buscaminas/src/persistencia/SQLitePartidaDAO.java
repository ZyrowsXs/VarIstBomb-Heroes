package persistencia;

import excepciones.PersistenciaException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SQLitePartidaDAO implements IPersistenciaDAO {
    private final String urlConexion;

    public SQLitePartidaDAO(String dbPath) {
        this.urlConexion = "jdbc:sqlite:" + dbPath;
        inicializarTablas();
    }

    private void inicializarTablas() {
        String sqlPartidas = "CREATE TABLE IF NOT EXISTS partidas ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "fecha TEXT NOT NULL,"
                + "jugador TEXT NOT NULL,"
                + "heroe TEXT NOT NULL,"
                + "dificultad TEXT NOT NULL,"
                + "tiempo_segundos INTEGER NOT NULL,"
                + "celdas_despejadas INTEGER NOT NULL,"
                + "resultado TEXT NOT NULL)";

        try (Connection conn = DriverManager.getConnection(urlConexion);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlPartidas);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo inicializar la base de datos SQLite.", e);
        }
    }

    @Override
    public void registrarPartida(PartidaDTO dto) {
        String sql = "INSERT INTO partidas (fecha, jugador, heroe, dificultad, tiempo_segundos, celdas_despejadas, resultado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(urlConexion);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dto.getFecha());
            ps.setString(2, dto.getJugador());
            ps.setString(3, dto.getHeroe());
            ps.setString(4, dto.getDificultad());
            ps.setInt(5, dto.getTiempoSegundos());
            ps.setInt(6, dto.getCeldasDespejadas());
            ps.setString(7, dto.getResultado());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar partida en SQLite.", e);
        }
    }

    @Override
    public PartidaDTO cargarPartida(int idPartida) {
        String sql = "SELECT * FROM partidas WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(urlConexion);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPartida);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new PartidaDTO(
                            rs.getInt("id"), rs.getString("fecha"), rs.getString("jugador"),
                            rs.getString("heroe"), rs.getString("dificultad"),
                            rs.getInt("tiempo_segundos"), rs.getInt("celdas_despejadas"),
                            rs.getString("resultado"));
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al cargar partida desde SQLite.", e);
        }
    }

    @Override
    public List<RegistroRanking> obtenerHistorialCompleto() {
        List<RegistroRanking> lista = new ArrayList<>();
        String sql = "SELECT fecha, jugador, heroe, dificultad, tiempo_segundos, resultado FROM partidas ORDER BY id DESC";
        try (Connection conn = DriverManager.getConnection(urlConexion);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new RegistroRanking(
                        rs.getString("fecha"), rs.getString("jugador"),
                        rs.getString("heroe"), rs.getString("dificultad"),
                        rs.getInt("tiempo_segundos"), rs.getString("resultado")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar historial.", e);
        }
        return lista;
    }

    @Override
    public List<RegistroRanking> obtenerTopRecords(String dificultad, int limite) {
        List<RegistroRanking> lista = new ArrayList<>();
        String sql = "SELECT fecha, jugador, heroe, dificultad, tiempo_segundos, resultado "
                + "FROM partidas WHERE resultado = 'VICTORIA' AND dificultad = ? "
                + "ORDER BY tiempo_segundos ASC LIMIT ?";
        try (Connection conn = DriverManager.getConnection(urlConexion);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dificultad);
            ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new RegistroRanking(
                            rs.getString("fecha"), rs.getString("jugador"),
                            rs.getString("heroe"), rs.getString("dificultad"),
                            rs.getInt("tiempo_segundos"), rs.getString("resultado")));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar top records.", e);
        }
        return lista;
    }
}
