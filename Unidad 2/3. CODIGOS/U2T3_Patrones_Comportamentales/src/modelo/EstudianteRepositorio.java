package modelo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Repositorio de persistencia en archivo plano para estudiantes.
 * Garantiza unicidad del ID en el archivo de datos.
 */
public class EstudianteRepositorio {
    private final Path rutaArchivo;

    public EstudianteRepositorio() {
        this("datos/estudiantes.txt");
    }

    public EstudianteRepositorio(String rutaArchivo) {
        if (rutaArchivo == null || rutaArchivo.trim().isEmpty()) {
            throw new IllegalArgumentException("La ruta del archivo no puede quedar vacia.");
        }
        this.rutaArchivo = Paths.get(rutaArchivo);
    }

    private void asegurarDirectorio() throws IOException {
        Path padre = rutaArchivo.getParent();
        if (padre != null) {
            Files.createDirectories(padre);
        }
    }

    private String entreComillas(String valor) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            if (c == '\\') {
                sb.append("\\\\");
            } else if (c == '"') {
                sb.append("\\\"");
            } else {
                sb.append(c);
            }
        }
        sb.append('"');
        return sb.toString();
    }

    private List<String> leerCampos(String linea) {
        List<String> campos = new ArrayList<>();
        int pos = 0;
        int len = linea.length();
        while (pos < len) {
            while (pos < len && Character.isWhitespace(linea.charAt(pos))) {
                pos++;
            }
            if (pos >= len) {
                break;
            }
            if (linea.charAt(pos) == '"') {
                pos++;
                StringBuilder valor = new StringBuilder();
                boolean cerrado = false;
                while (pos < len) {
                    char c = linea.charAt(pos++);
                    if (c == '\\' && pos < len) {
                        valor.append(linea.charAt(pos++));
                    } else if (c == '"') {
                        cerrado = true;
                        break;
                    } else {
                        valor.append(c);
                    }
                }
                if (!cerrado) {
                    throw new IllegalArgumentException("Comilla sin cerrar");
                }
                campos.add(valor.toString());
            } else {
                int inicio = pos;
                while (pos < len && !Character.isWhitespace(linea.charAt(pos))) {
                    pos++;
                }
                campos.add(linea.substring(inicio, pos));
            }
        }
        return campos;
    }

    private Estudiante leerRegistro(String linea, int numeroLinea) {
        List<String> campos;
        try {
            campos = leerCampos(linea);
            if (campos.size() < 7) {
                throw new IllegalArgumentException("Columnas insuficientes");
            }
            String id = campos.get(0);
            String apellidos = campos.get(1);
            String nombres = campos.get(2);
            String email = campos.get(3);
            double p1 = Double.parseDouble(campos.get(4));
            double p2 = Double.parseDouble(campos.get(5));
            double p3 = Double.parseDouble(campos.get(6));
            return new Estudiante(id, apellidos, nombres, email, p1, p2, p3);
        } catch (Exception e) {
            throw new IllegalStateException(
                "Registro invalido en " + rutaArchivo + ", linea " + numeroLinea + ": " + e.getMessage()
            );
        }
    }

    public List<Estudiante> obtenerTodos() {
        List<Estudiante> estudiantes = new ArrayList<>();
        if (!Files.exists(rutaArchivo)) {
            return estudiantes;
        }
        try {
            List<String> lineas = Files.readAllLines(rutaArchivo, StandardCharsets.UTF_8);
            int numLinea = 0;
            for (String linea : lineas) {
                numLinea++;
                String limpia = linea.trim();
                if (!limpia.isEmpty()) {
                    estudiantes.add(leerRegistro(limpia, numLinea));
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo: " + rutaArchivo, e);
        }
        return estudiantes;
    }

    public Estudiante obtenerPorId(String id) {
        if (!Estudiante.esIdValido(id)) {
            throw new IllegalArgumentException("El ID debe tener el formato L00XXXXXX.");
        }
        for (Estudiante est : obtenerTodos()) {
            if (est.getId().equals(id.trim())) {
                return est;
            }
        }
        throw new IllegalArgumentException("No se encontro un estudiante con el ID " + id + ".");
    }

    private void guardar(List<Estudiante> estudiantes) {
        try {
            asegurarDirectorio();
            List<String> lineas = new ArrayList<>();
            for (Estudiante est : estudiantes) {
                lineas.add(String.format(
                    Locale.US,
                    "%s %s %s %s %.2f %.2f %.2f %.2f %s",
                    est.getId(),
                    entreComillas(est.getApellidos()),
                    entreComillas(est.getNombres()),
                    entreComillas(est.getEmail()),
                    est.getNotaP1(),
                    est.getNotaP2(),
                    est.getNotaP3(),
                    est.getPromedio(),
                    entreComillas(est.getResultado())
                ));
            }
            Files.write(rutaArchivo, lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar en el archivo: " + rutaArchivo, e);
        }
    }

    public void registrar(Estudiante estudiante) {
        List<Estudiante> lista = obtenerTodos();
        for (Estudiante existente : lista) {
            if (existente.getId().equals(estudiante.getId())) {
                throw new IllegalArgumentException("Ya existe un estudiante con el ID " + estudiante.getId() + ".");
            }
        }
        lista.add(estudiante);
        guardar(lista);
    }

    public void actualizar(Estudiante estudiante) {
        List<Estudiante> lista = obtenerTodos();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId().equals(estudiante.getId())) {
                lista.set(i, estudiante);
                guardar(lista);
                return;
            }
        }
        throw new IllegalArgumentException("No se encontro un estudiante con el ID " + estudiante.getId() + ".");
    }

    public void eliminar(String id) {
        if (!Estudiante.esIdValido(id)) {
            throw new IllegalArgumentException("El ID debe tener el formato L00XXXXXX.");
        }
        List<Estudiante> lista = obtenerTodos();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId().equals(id.trim())) {
                lista.remove(i);
                guardar(lista);
                return;
            }
        }
        throw new IllegalArgumentException("No se encontro un estudiante con el ID " + id + ".");
    }
}

