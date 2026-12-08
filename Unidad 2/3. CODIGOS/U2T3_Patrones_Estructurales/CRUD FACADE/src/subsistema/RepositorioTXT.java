package subsistema;

import modelo.Estudiante;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class RepositorioTXT {
    private final Path rutaArchivo = Paths.get("datos", "estudiantes.txt");

    public RepositorioTXT() {
        inicializarArchivo();
    }

    private void inicializarArchivo() {
        try {
            if (!Files.exists(rutaArchivo.getParent())) {
                Files.createDirectories(rutaArchivo.getParent());
            }
            if (!Files.exists(rutaArchivo)) {
                Files.createFile(rutaArchivo);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al inicializar datos/estudiantes.txt: " + e.getMessage());
        }
    }

    public List<Estudiante> leerTodos() {
        List<Estudiante> lista = new ArrayList<>();
        try {
            List<String> lineas = Files.readAllLines(rutaArchivo, StandardCharsets.UTF_8);
            for (String linea : lineas) {
                if (!linea.trim().isEmpty()) {
                    Estudiante est = Estudiante.fromLineaTXT(linea);
                    if (est != null) {
                        lista.add(est);
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al leer el archivo: " + e.getMessage());
        }
        return lista;
    }

    public void agregar(Estudiante estudiante) {
        try (BufferedWriter writer = Files.newBufferedWriter(rutaArchivo, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
            writer.write(estudiante.toLineaTXT());
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el estudiante: " + e.getMessage());
        }
    }

    public void guardarTodos(List<Estudiante> lista) {
        try (BufferedWriter writer = Files.newBufferedWriter(rutaArchivo, StandardCharsets.UTF_8,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE)) {
            for (Estudiante est : lista) {
                writer.write(est.toLineaTXT());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al reescribir el archivo: " + e.getMessage());
        }
    }
}