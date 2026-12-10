# Buscaminas Héroes (`VarIstBomb-Heroes`)

Juego de **Buscaminas táctico** desarrollado en Java Swing (Lenguajes de Programación III — UCSM) que combina las reglas clásicas del Buscaminas con **4 héroes jugables**, habilidades especiales basadas en energía, sistema **Deshacer/Rehacer**, concurrencia con **`SwingWorker`**, tema **Oscuro/Claro**, sprites PNG propios y persistencia en **SQLite** con respaldo binario y exportación a **CSV**.

---

## Características principales

- **Primer Clic Seguro y Cascada BFS:** las minas se distribuyen después del primer clic protegiendo el cuadrante `3x3` inicial; las casillas con `0` minas vecinas se despejan mediante búsqueda en anchura (**BFS iterativo** con `ArrayDeque`) evitando desbordamiento de pila.
- **4 Héroes Tácticos y 4 Dificultades:** habilidades activas y pasivas intercambiables dinámicamente.
- **Deshacer / Rehacer (`Ctrl+Z` / `Ctrl+Y`):** historial reversible de hasta 100 acciones (descubrir celdas, colocar/quitar marcas y activar poderes).
- **Interfaz Swing Avanzada:** `JFrame` con `BorderLayout`, `JMenuBar` con atajos (`Ctrl+N`, `Ctrl+O`, `Ctrl+Z`, `Ctrl+Y`, `F2`), 3 `JDialog` modales, `JTable` con `AbstractTableModel`, `TableRowSorter` numérico y `DefaultTableCellRenderer` por estado (`VICTORIA` / `DERROTA`).
- **Temas e Iconografía:** alternancia en vivo entre **Modo Oscuro** y **Modo Claro** (`GestorTema`) con 10 sprites PNG integrados (`GestorRecursos`).
- **Persistencia Dual:** base de datos local **SQLite** (`buscaminas.db`) con consultas parametrizadas (`PreparedStatement`), respaldo automático serializado (`buscaminas_historial.dat`) si no está el driver JDBC, e importación/exportación **CSV** mediante `JFileChooser`.

---

## Héroes jugables

| Héroe | Rol | Costo | Poder activo | Habilidad pasiva |
|---|---|---:|---|---|
| **Zapador Táctico** | Defensa y Desactivación | 40 | Neutraliza una mina sin detonar y recalcula vecinas. | Traje Antiexplosivos (1 escudo absorbe una detonación). |
| **Explorador Radar** | Reconocimiento | 30 | Pulso Sonar `3x3` visual durante 2.5 s sin revelar celdas. | Ojo Clínico (+10 energía al abanderar una mina real). |
| **Ingeniero Geodesta** | Excavación | 50 | *Safe Sweep*: descubre automáticamente hasta 3 celdas seguras. | Despeje rápido de zonas seguras. |
| **Crono-Táctico** | Control Temporal | 45 | Congela el cronómetro durante 30 segundos. | Control temporal sin penalización. |

---

## Niveles de dificultad

| Nivel | Dimensiones | Minas |
|---|---|---:|
| **Principiante** | `8 x 8` | 10 |
| **Intermedio** | `16 x 16` | 40 |
| **Experto** | `16 x 30` | 99 |
| **Personalizada** | `5..40 x 5..40` | Validada (`1` a `filas * cols - 9`) |

---

## Arquitectura MVC y Patrones de Diseño

El proyecto separa estrictamente la lógica de dominio, la interfaz gráfica, la coordinación y el almacenamiento:

- **MVC:**
  - `modelo`: reglas puras del juego (`JuegoModelo`, `Tablero`, `Celda`, `Heroe`, `ResultadoPoder`, `EstadoJuego`) sin dependencias de Swing.
  - `vista`: interfaz Swing (`VentanaPrincipal`, `TableroPanel`, `PanelEstadisticas`, `PanelHeroe`, 3 `JDialog`, `HistorialPartidasTableModel`, `EstadoPartidaTableCellRenderer`, `GestorTema`, `GestorRecursos`). No importa al controlador ni al DAO.
  - `controlador`: `JuegoController`, `CargarPartidaWorker` y `GeneradorTableroWorker`.
  - `persistencia`: `IPersistenciaDAO`, `SQLitePartidaDAO`, `ArchivoSerializadoDAO`, `PartidaDTO`, `RegistroRanking`.
  - `excepciones`: `BuscaminasException` (`RuntimeException`) y subclases (`CeldaYaReveladaException`, `PoderSinEnergiaException`, `PartidaFinalizadaException`, `PersistenciaException`).
- **Patrones implementados (`patrones.*`):**
  - **Strategy (`patrones.strategy`):** `IDificultadStrategy` (`DificultadBase` y los 4 niveles) e `IPoderStrategy` (los 4 poderes de héroe).
  - **Observer (`patrones.observer`):** `JuegoModelo` (`IObservable`) notifica `EventoJuego` (`TipoEventoJuego`) a `VentanaPrincipal`, `TableroPanel`, `PanelEstadisticas` y `PanelHeroe` (`IObserver`).
  - **Command (`patrones.command`):** `ICommand` (`DescubrirCeldaCommand`, `MarcarBanderaCommand`, `ActivarPoderCommand`) gestionados por `GestorComandos`.

---

## Requisitos y ejecución

- **Requisito:** Java **JDK / JRE 17 o superior**.

### Opción 1: Ejecutar directamente con el `.jar` (recomendado)
`BuscaminasHeroes.jar` ya incluye todas las clases compiladas, los iconos PNG y el driver `sqlite-jdbc`:

```bash
java -jar BuscaminasHeroes.jar
```

### Opción 2: Compilar y ejecutar desde el código fuente

**En macOS / Linux:**
```bash
cd buscaminas
mkdir -p bin/vista
javac -encoding UTF-8 -cp "lib/*" -d bin $(find src -name "*.java")
cp -r src/vista/imagenes bin/vista/
java -cp "bin:lib/*" App
```

**En Windows (PowerShell):**
```powershell
cd buscaminas
New-Item -ItemType Directory -Force -Path bin\vista | Out-Null
$files = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -cp "lib/*" -d bin $files
Copy-Item -Recurse -Force src\vista\imagenes bin\vista\
java -cp "bin;lib/*" App
```

---

## Controles y atajos

| Acción | Control / Atajo |
|---|---|
| Descubrir casilla / Aplicar poder | Clic izquierdo |
| Ciclar marca (`NINGUNA → BANDERA → ?`) | Clic derecho |
| Reiniciar partida | `F2` o botón **Reiniciar** / `Ctrl+N` |
| Deshacer / Rehacer jugada | `Ctrl+Z` / `Ctrl+Y` |
| Cargar historial asíncrono (`SwingWorker`) | `Ctrl+O` (menú **Archivo**) |

---

## Equipo

- **Carlos Suarez**
- **Yuri Riega**
- **Sebastian**
- **Leandro Morani**

---

## Licencia

Distribuido bajo la licencia incluida en [LICENSE](LICENSE).
