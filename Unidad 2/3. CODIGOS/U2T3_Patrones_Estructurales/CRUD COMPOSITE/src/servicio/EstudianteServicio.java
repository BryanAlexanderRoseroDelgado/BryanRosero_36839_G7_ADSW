package servicio;

import compuesto.ComponenteAcademico;
import compuesto.Estudiante;
import compuesto.GrupoEstudiantes;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class EstudianteServicio {
    private static final double NOTA_MINIMA = 14.00;
    private final Path rutaArchivo = Paths.get("datos", "estudiantes.txt");
    private final ValidadorNotas validador = new ValidadorNotas();

    public EstudianteServicio() {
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

    private void verificarCodigoUnico(String codigo, List<Estudiante> existentes) {
        for (Estudiante e : existentes) {
            if (e.getCodigo().equals(codigo)) {
                throw new IllegalArgumentException("Ya existe un estudiante registrado con el código: " + codigo);
            }
        }
    }

    private double calcularPromedio(double p1, double p2, double p3) {
        return BigDecimal.valueOf((p1 + p2 + p3) / 3.0)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private String determinarEstado(double promedio) {
        return promedio >= NOTA_MINIMA ? "APROBADO" : "REPROBADO";
    }

    public void registrar(String codigoIngresado, String nombres, String apellidos, String correo,
                          String p1Str, String p2Str, String p3Str) {
        String codigo = validador.validarCodigo(codigoIngresado);
        validador.validarDatosPersonales(nombres, apellidos, correo);
        double p1 = validador.validarYNormalizarNota(p1Str, "Parcial 1");
        double p2 = validador.validarYNormalizarNota(p2Str, "Parcial 2");
        double p3 = validador.validarYNormalizarNota(p3Str, "Parcial 3");

        double promedio = calcularPromedio(p1, p2, p3);
        String estado = determinarEstado(promedio);

        List<Estudiante> actuales = leerTodos();
        verificarCodigoUnico(codigo, actuales);

        Estudiante nuevo = new Estudiante(
                codigo, nombres.trim(), apellidos.trim(), correo.trim(),
                p1, p2, p3, promedio, estado
        );

        try (BufferedWriter writer = Files.newBufferedWriter(rutaArchivo, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
            writer.write(nuevo.toLineaTXT());
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Error al registrar estudiante: " + e.getMessage());
        }
    }

    public void actualizar(String codigo, String nombres, String apellidos, String correo,
                           String p1Str, String p2Str, String p3Str) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Seleccione un estudiante de la tabla para actualizar.");
        }

        validador.validarDatosPersonales(nombres, apellidos, correo);
        double p1 = validador.validarYNormalizarNota(p1Str, "Parcial 1");
        double p2 = validador.validarYNormalizarNota(p2Str, "Parcial 2");
        double p3 = validador.validarYNormalizarNota(p3Str, "Parcial 3");

        double promedio = calcularPromedio(p1, p2, p3);
        String estado = determinarEstado(promedio);

        List<Estudiante> lista = leerTodos();
        boolean encontrado = false;

        for (Estudiante est : lista) {
            if (est.getCodigo().equals(codigo.trim())) {
                est.setNombres(nombres.trim());
                est.setApellidos(apellidos.trim());
                est.setCorreo(correo.trim());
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
        guardarTodos(lista);
    }

    public void eliminar(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Seleccione un estudiante de la tabla para eliminar.");
        }
        List<Estudiante> lista = leerTodos();
        boolean eliminado = lista.removeIf(est -> est.getCodigo().equals(codigo.trim()));
        if (!eliminado) {
            throw new IllegalArgumentException("No se pudo eliminar. Código no encontrado: " + codigo);
        }
        guardarTodos(lista);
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

    private void guardarTodos(List<Estudiante> lista) {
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

    // Construye el árbol Composite: Curso General -> (Grupo Aprobados + Grupo Reprobados)
    public Map<String, ComponenteAcademico> construirJerarquiaAcademica() {
        GrupoEstudiantes cursoGeneral = new GrupoEstudiantes("Curso General (Todos)");
        GrupoEstudiantes grupoAprobados = new GrupoEstudiantes("Grupo Aprobados (>= 14.00)");
        GrupoEstudiantes grupoReprobados = new GrupoEstudiantes("Grupo Reprobados (< 14.00)");

        for (Estudiante est : leerTodos()) {
            if ("APROBADO".equals(est.getEstado())) {
                grupoAprobados.agregar(est);
            } else {
                grupoReprobados.agregar(est);
            }
        }

        // El compuesto raíz contiene a los dos subgrupos compuestos
        cursoGeneral.agregar(grupoAprobados);
        cursoGeneral.agregar(grupoReprobados);

        Map<String, ComponenteAcademico> nodos = new LinkedHashMap<>();
        nodos.put(cursoGeneral.getNombreComponente(), cursoGeneral);
        nodos.put(grupoAprobados.getNombreComponente(), grupoAprobados);
        nodos.put(grupoReprobados.getNombreComponente(), grupoReprobados);
        return nodos;
    }
}