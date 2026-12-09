package persistencia;

import excepciones.PersistenciaException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ArchivoSerializadoDAO implements IPersistenciaDAO {
    private final File archivoBinario;
    private final List<PartidaDTO> cache;

    @SuppressWarnings("unchecked")
    public ArchivoSerializadoDAO(String rutaArchivo) {
        this.archivoBinario = new File(rutaArchivo);
        if (archivoBinario.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivoBinario))) {
                this.cache = (List<PartidaDTO>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                throw new PersistenciaException("Error al leer archivo serializado.", e);
            }
        } else {
            this.cache = new ArrayList<>();
        }
    }

    @Override
    public synchronized void registrarPartida(PartidaDTO partida) {
        partida.setId(cache.size() + 1);
        cache.add(partida);
        guardarArchivo();
    }

    private void guardarArchivo() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(archivoBinario))) {
            oos.writeObject(cache);
        } catch (IOException e) {
            throw new PersistenciaException("Error al serializar partidas.", e);
        }
    }

    @Override
    public PartidaDTO cargarPartida(int idPartida) {
        return cache.stream().filter(p -> p.getId() == idPartida).findFirst().orElse(null);
    }

    @Override
    public List<RegistroRanking> obtenerHistorialCompleto() {
        List<RegistroRanking> lista = new ArrayList<>();
        for (int i = cache.size() - 1; i >= 0; i--) {
            PartidaDTO p = cache.get(i);
            lista.add(new RegistroRanking(p.getFecha(), p.getJugador(), p.getHeroe(),
                    p.getDificultad(), p.getTiempoSegundos(), p.getResultado()));
        }
        return lista;
    }

    @Override
    public List<RegistroRanking> obtenerTopRecords(String dificultad, int limite) {
        return cache.stream()
                .filter(p -> "VICTORIA".equals(p.getResultado()) && p.getDificultad().equalsIgnoreCase(dificultad))
                .sorted(Comparator.comparingInt(PartidaDTO::getTiempoSegundos))
                .limit(limite)
                .map(p -> new RegistroRanking(p.getFecha(), p.getJugador(), p.getHeroe(),
                        p.getDificultad(), p.getTiempoSegundos(), p.getResultado()))
                .toList();
    }

    public static void exportarACSV(List<RegistroRanking> registros, File destino) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(destino))) {
            bw.write("Fecha,Jugador,Heroe,Dificultad,TiempoSegundos,Resultado");
            bw.newLine();
            for (RegistroRanking r : registros) {
                bw.write(String.format("%s,%s,%s,%s,%d,%s",
                        r.getFecha(), r.getJugador(), r.getHeroe(),
                        r.getDificultad(), r.getTiempoSegundos(), r.getResultado()));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo exportar el CSV.", e);
        }
    }

    public static List<RegistroRanking> importarDeCSV(File origen) {
        List<RegistroRanking> lista = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(origen))) {
            String linea = br.readLine(); // Saltar cabecera
            while ((linea = br.readLine()) != null) {
                String[] cols = linea.split(",");
                if (cols.length >= 6) {
                    lista.add(new RegistroRanking(cols[0], cols[1], cols[2],
                            cols[3], Integer.parseInt(cols[4].trim()), cols[5]));
                }
            }
        } catch (IOException | NumberFormatException e) {
            throw new PersistenciaException("No se pudo importar el CSV.", e);
        }
        return lista;
    }
}
