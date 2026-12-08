package receptor;

import modelo.Estudiante;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * [Patrón Command - Receiver]
 * Contiene la lógica real de negocio, validaciones estrictas de campos obligatorios
 * y persistencia en datos/estudiantes.txt.
 */
public class EstudianteRepositorio {
    private final Path rutaArchivo = Paths.get("datos", "estudiantes.txt");
    private static final String REGEX_ID = "^L00\\d{6}$";
    private static final String REGEX_EMAIL = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";

    public EstudianteRepositorio() {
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
            throw new RuntimeException("Error al inicializar el archivo de datos: " + e.getMessage());
        }
    }

    public List<Estudiante> listarTodos() {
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
            throw new RuntimeException("Error al leer estudiantes: " + e.getMessage());
        }
        return lista;
    }

    public void registrar(String codigo, String nombres, String apellidos, String correo) {
        String codigoLimpio = validarCodigo(codigo);
        validarDatos(nombres, apellidos, correo);

        // Verifica que el ID sea único antes de guardarlo en el archivo
        for (Estudiante existente : listarTodos()) {
            if (existente.getCodigo().equals(codigoLimpio)) {
                throw new IllegalArgumentException("Ya existe un estudiante registrado con el ID: " + codigoLimpio);
            }
        }

        Estudiante nuevo = new Estudiante(
            codigoLimpio,
            nombres.trim(),
            apellidos.trim(),
            correo.trim()
        );

        try (BufferedWriter writer = Files.newBufferedWriter(rutaArchivo, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
            writer.write(nuevo.toLineaTXT());
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar en el archivo: " + e.getMessage());
        }
    }

    public boolean actualizar(String codigo, String nombres, String apellidos, String correo) {
        String codigoLimpio = validarCodigo(codigo);
        validarDatos(nombres, apellidos, correo);

        List<Estudiante> lista = listarTodos();
        boolean encontrado = false;

        for (Estudiante est : lista) {
            if (est.getCodigo().equals(codigoLimpio)) {
                est.setNombres(nombres.trim());
                est.setApellidos(apellidos.trim());
                est.setCorreo(correo.trim());
                encontrado = true;
                break;
            }
        }

        if (encontrado) {
            reescribirArchivo(lista);
        }
        return encontrado;
    }

    public boolean eliminar(String codigo) {
        String codigoLimpio = validarCodigo(codigo);
        List<Estudiante> lista = listarTodos();
        boolean eliminado = lista.removeIf(est -> est.getCodigo().equals(codigoLimpio));
        if (eliminado) {
            reescribirArchivo(lista);
        }
        return eliminado;
    }

    private void reescribirArchivo(List<Estudiante> lista) {
        try (BufferedWriter writer = Files.newBufferedWriter(rutaArchivo, StandardCharsets.UTF_8,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE)) {
            for (Estudiante est : lista) {
                writer.write(est.toLineaTXT());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al actualizar el archivo: " + e.getMessage());
        }
    }

    private String validarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID del estudiante es obligatorio.");
        }
        String limpio = codigo.trim();
        if (!limpio.matches(REGEX_ID)) {
            throw new IllegalArgumentException(
                "El ID debe seguir la estructura L00XXXXXX (ejemplo: L00412021)."
            );
        }
        return limpio;
    }

    private void validarDatos(String nombres, String apellidos, String correo) {
        if (nombres == null || nombres.trim().isEmpty() ||
            apellidos == null || apellidos.trim().isEmpty() ||
            correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Todos los campos obligatorios (ID, Nombres, Apellidos y Email) deben completarse."
            );
        }
        if (nombres.contains("|") || apellidos.contains("|") || correo.contains("|")) {
            throw new IllegalArgumentException("Los campos de texto no pueden contener el carácter '|'.");
        }
        if (!correo.trim().matches(REGEX_EMAIL)) {
            throw new IllegalArgumentException("El correo electrónico no tiene un formato válido.");
        }
    }
}
