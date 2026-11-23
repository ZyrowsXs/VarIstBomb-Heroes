    package Permanencia;
    import java.io.BufferedWriter;
    import java.io.File;
    import java.io.FileWriter;
    import java.io.IOException;
    import java.time.LocalDateTime;
    import java.time.format.DateTimeFormatter;
    public class GestorLog {
        private static final String RUTA_LOG = "log.txt";
        private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        public static void registrar(String tipo, String mensaje) {
            String fechaHora = LocalDateTime.now().format(FORMATO);
            String linea = String.format("[%s] [%s] %s", fechaHora, tipo.toUpperCase(), mensaje);
            try (FileWriter fw = new FileWriter(new File(RUTA_LOG), true);
                BufferedWriter bw = new BufferedWriter(fw)) {
                
                bw.write(linea);
                bw.newLine();
            } catch (IOException e) {
                System.err.println("Error al escribir en el log: " + e.getMessage());
            }
        }
        public static void registrarAcceso(String usuario, String dificultad) {
        registrar("Informeacion", "Inicio de sesion exitoso: " + usuario + " Dificultad Nivel: " + dificultad);
    }
}
