package componente;

import modelo.Estudiante;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class EstudianteRepositorio implements IEstudianteServicio {
    private final Path rutaArchivo = Paths.get("datos", "estudiantes.txt");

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
            throw new RuntimeException("Error al inicializar datos/estudiantes.txt: " + e.getMessage());
        }
    }

    private void verificarCodigoUnico(String codigo) {
        for (Estudiante e : listarTodos()) {
            if (e.getCodigo().equals(codigo)) {
                throw new IllegalArgumentException("Ya existe un estudiante registrado con el código: " + codigo);
            }
        }
    }

    // Este método recibe datos completos y procesados desde la cadena de decoradores
    public void guardarProcesado(String codigo, String nombres, String apellidos, String correo,
                                 double p1, double p2, double p3, double promedio, String estado) {
        verificarCodigoUnico(codigo);
        Estudiante nuevo = new Estudiante(codigo, nombres, apellidos, correo, p1, p2, p3, promedio, estado);

        try (BufferedWriter writer = Files.newBufferedWriter(rutaArchivo, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
            writer.write(nuevo.toLineaTXT());
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Error al escribir en estudiantes.txt: " + e.getMessage());
        }
    }

    public void actualizarProcesado(String codigo, String nombres, String apellidos, String correo,
                                    double p1, double p2, double p3, double promedio, String estado) {
        List<Estudiante> lista = listarTodos();
        boolean encontrado = false;

        for (Estudiante est : lista) {
            if (est.getCodigo().equals(codigo)) {
                est.setNombres(nombres);
                est.setApellidos(apellidos);
                est.setCorreo(correo);
                est.setParcial1(p1);
                est.setParcial2(p2);
                est.setParcial3(p3);
                est.setPromedio(promedio);
                est.setEstado(estado);
                encontrado = true;
                break;
            }
        }

        if (!encontrado) {
            throw new IllegalArgumentException("No se encontró el estudiante con código: " + codigo);
        }
        reescribirArchivo(lista);
    }

    @Override
    public void registrar(String codigo, String nombres, String apellidos, String correo, String p1Str, String p2Str, String p3Str) {
        double p1 = Double.parseDouble(p1Str);
        double p2 = Double.parseDouble(p2Str);
        double p3 = Double.parseDouble(p3Str);
        double prom = (p1 + p2 + p3) / 3.0;
        String estado = prom >= 14.0 ? "APROBADO" : "REPROBADO";
        guardarProcesado(codigo.trim(), nombres.trim(), apellidos.trim(), correo.trim(), p1, p2, p3, prom, estado);
    }

    @Override
    public void actualizar(String codigo, String nombres, String apellidos, String correo, String p1Str, String p2Str, String p3Str) {
        double p1 = Double.parseDouble(p1Str);
        double p2 = Double.parseDouble(p2Str);
        double p3 = Double.parseDouble(p3Str);
        double prom = (p1 + p2 + p3) / 3.0;
        String estado = prom >= 14.0 ? "APROBADO" : "REPROBADO";
        actualizarProcesado(codigo, nombres.trim(), apellidos.trim(), correo.trim(), p1, p2, p3, prom, estado);
    }

    @Override
    public void eliminar(String codigo) {
        List<Estudiante> lista = listarTodos();
        boolean eliminado = lista.removeIf(est -> est.getCodigo().equals(codigo));
        if (!eliminado) {
            throw new IllegalArgumentException("No se pudo eliminar. Código no encontrado: " + codigo);
        }
        reescribirArchivo(lista);
    }

    @Override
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
            throw new RuntimeException("Error al leer estudiantes.txt: " + e.getMessage());
        }
        return lista;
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
}