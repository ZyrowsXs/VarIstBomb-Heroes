package persistencia;

import excepciones.PersistenciaException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Implementación DAO basada en serialización binaria (.dat) y exportación CSV.
 */
public class ArchivoSerializadoDAO implements IPersistenciaDAO {
    private static final String PREFIJO_PARTIDA = "partida_";
    private static final String EXTENSION_DAT = ".dat";
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final Path directorioBase;

    public ArchivoSerializadoDAO() throws PersistenciaException {
        this(Paths.get("data"));
    }

    public ArchivoSerializadoDAO(Path directorioBase) throws PersistenciaException {
        if (directorioBase == null) {
            throw new PersistenciaException("El directorio base no puede ser nulo.");
        }
        this.directorioBase = directorioBase;
        asegurarDirectorio(this.directorioBase);
    }

    public Path getDirectorioBase() {
        return directorioBase;
    }

    @Override
    public void registrarPartida(PartidaDTO dto) throws PersistenciaException {
        if (dto == null) {
            throw new PersistenciaException("La partida a registrar no puede ser nula.");
        }
        asegurarDirectorio(directorioBase);

        if (dto.getIdPartida() <= 0) {
            dto.setIdPartida(calcularSiguienteId());
        }
        if (dto.getFecha() == null || dto.getFecha().isBlank()) {
            dto.setFecha(LocalDateTime.now().format(FORMATO_FECHA));
        }

        Path archivo = rutaPartida(dto.getIdPartida());
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(archivo))) {
            oos.writeObject(dto);
        } catch (IOException e) {
            throw new PersistenciaException("Error al serializar la partida " + dto.getIdPartida() + " en " + archivo, e);
        }
    }

    @Override
    public PartidaDTO cargarPartida(int idPartida) throws PersistenciaException {
        Path archivo = rutaPartida(idPartida);
        if (!Files.exists(archivo)) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(archivo))) {
            Object obj = ois.readObject();
            if (!(obj instanceof PartidaDTO)) {
                throw new PersistenciaException("El archivo " + archivo + " no contiene un PartidaDTO válido.");
            }
            return (PartidaDTO) obj;
        } catch (IOException | ClassNotFoundException e) {
            throw new PersistenciaException("Error al deserializar la partida " + idPartida + " desde " + archivo, e);
        }
    }

    @Override
    public List<PartidaDTO> listarPartidas() throws PersistenciaException {
        asegurarDirectorio(directorioBase);
        List<PartidaDTO> partidas = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directorioBase, PREFIJO_PARTIDA + "*" + EXTENSION_DAT)) {
            for (Path archivo : stream) {
                if (Files.isRegularFile(archivo)) {
                    partidas.add(leerArchivoPartida(archivo));
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("Error al listar partidas en " + directorioBase, e);
        }
        partidas.sort(Comparator.comparingInt(PartidaDTO::getIdPartida).reversed());
        return partidas;
    }

    @Override
    public List<RegistroRanking> obtenerTopRecords(String dificultad) throws PersistenciaException {
        List<PartidaDTO> partidas = listarPartidas();
        List<RegistroRanking> records = new ArrayList<>();
        boolean filtrar = dificultad != null && !dificultad.isBlank();

        int idSeq = 1;
        for (PartidaDTO p : partidas) {
            if (!"VICTORIA".equalsIgnoreCase(p.getResultado())) {
                continue;
            }
            if (filtrar && !dificultad.equalsIgnoreCase(p.getDificultad())) {
                continue;
            }
            records.add(new RegistroRanking(
                    idSeq++,
                    p.getJugador(),
                    p.getDificultad(),
                    p.getTiempoSegundos(),
                    p.getHeroe(),
                    p.getFecha() != null ? p.getFecha() : ""
            ));
        }
        records.sort(Comparator.comparingInt(RegistroRanking::getTiempoSegundos));
        return records;
    }

    @Override
    public List<RegistroRanking> obtenerTopRecords(String dificultad, int limite) throws PersistenciaException {
        List<RegistroRanking> records = obtenerTopRecords(dificultad);
        if (limite > 0 && records.size() > limite) {
            return new ArrayList<>(records.subList(0, limite));
        }
        return records;
    }

    @Override
    public void exportarRankingCSV(Path destino) throws PersistenciaException {
        escribirCsvRanking(destino, obtenerTopRecords(null));
    }

    @Override
    public List<RegistroRanking> importarDeCSV(Path origen) throws PersistenciaException {
        return leerCsvRanking(origen);
    }

    static List<RegistroRanking> leerCsvRanking(Path origen) throws PersistenciaException {
        if (origen == null) {
            throw new PersistenciaException("La ruta origen del CSV no puede ser nula.");
        }
        if (!Files.exists(origen)) {
            throw new PersistenciaException("El archivo CSV no existe: " + origen);
        }
        List<RegistroRanking> registros = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(origen, StandardCharsets.UTF_8)) {
            // Saltar cabecera
            String linea = reader.readLine();
            if (linea == null) {
                return registros;
            }
            int idSeq = 1;
            while ((linea = reader.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                List<String> campos = parsearLineaCsv(linea);
                if (campos.size() < 5) {
                    throw new PersistenciaException("Línea CSV inválida (se esperaban al menos 5 columnas): " + linea);
                }
                int tiempoSegundos;
                try {
                    tiempoSegundos = Integer.parseInt(campos.get(2).trim());
                } catch (NumberFormatException e) {
                    throw new PersistenciaException("Tiempo inválido en CSV: " + campos.get(2), e);
                }
                String resultado = campos.size() >= 6 && !campos.get(5).isBlank() ? campos.get(5) : "VICTORIA";
                registros.add(new RegistroRanking(
                        idSeq++,
                        campos.get(0),
                        campos.get(1),
                        tiempoSegundos,
                        campos.get(3),
                        campos.get(4),
                        resultado
                ));
            }
            return registros;
        } catch (IOException e) {
            throw new PersistenciaException("Error al importar ranking CSV desde " + origen, e);
        }
    }

    private static List<String> parsearLineaCsv(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean enComillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (enComillas) {
                if (c == '"') {
                    if (i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                        actual.append('"');
                        i++;
                    } else {
                        enComillas = false;
                    }
                } else {
                    actual.append(c);
                }
            } else if (c == '"') {
                enComillas = true;
            } else if (c == ',') {
                campos.add(actual.toString());
                actual.setLength(0);
            } else {
                actual.append(c);
            }
        }
        campos.add(actual.toString());
        return campos;
    }

    static void escribirCsvRanking(Path destino, List<RegistroRanking> registros) throws PersistenciaException {
        if (destino == null) {
            throw new PersistenciaException("La ruta destino del CSV no puede ser nula.");
        }
        Path padre = destino.getParent();
        if (padre != null) {
            asegurarDirectorio(padre);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
            writer.write("jugador,dificultad,tiempo_segundos,heroe,fecha");
            writer.newLine();
            for (RegistroRanking r : registros) {
                writer.write(escaparCsv(r.getJugador()));
                writer.write(',');
                writer.write(escaparCsv(r.getDificultad()));
                writer.write(',');
                writer.write(String.valueOf(r.getTiempoSegundos()));
                writer.write(',');
                writer.write(escaparCsv(r.getHeroe()));
                writer.write(',');
                writer.write(escaparCsv(r.getFecha()));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new PersistenciaException("Error al exportar ranking CSV en " + destino, e);
        }
    }

    private static String escaparCsv(String valor) {
        if (valor == null) {
            return "";
        }
        boolean requiereComillas = valor.contains(",") || valor.contains("\"")
                || valor.contains("\n") || valor.contains("\r");
        if (!requiereComillas) {
            return valor;
        }
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }

    private static void asegurarDirectorio(Path dir) throws PersistenciaException {
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo crear el directorio " + dir, e);
        }
    }

    private Path rutaPartida(int idPartida) {
        return directorioBase.resolve(PREFIJO_PARTIDA + idPartida + EXTENSION_DAT);
    }

    private int calcularSiguienteId() throws PersistenciaException {
        int maxId = 0;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directorioBase, PREFIJO_PARTIDA + "*" + EXTENSION_DAT)) {
            for (Path archivo : stream) {
                String nombre = archivo.getFileName().toString();
                String numStr = nombre.substring(PREFIJO_PARTIDA.length(), nombre.length() - EXTENSION_DAT.length());
                try {
                    int id = Integer.parseInt(numStr);
                    if (id > maxId) {
                        maxId = id;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignorar archivos que no sigan formato numérico estricto
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("Error al calcular siguiente ID en " + directorioBase, e);
        }
        return maxId + 1;
    }

    private PartidaDTO leerArchivoPartida(Path archivo) throws PersistenciaException {
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(archivo))) {
            Object obj = ois.readObject();
            if (!(obj instanceof PartidaDTO)) {
                throw new PersistenciaException("Archivo inválido (no es PartidaDTO): " + archivo);
            }
            return (PartidaDTO) obj;
        } catch (IOException | ClassNotFoundException e) {
            throw new PersistenciaException("Error al leer partida desde " + archivo, e);
        }
    }
}
