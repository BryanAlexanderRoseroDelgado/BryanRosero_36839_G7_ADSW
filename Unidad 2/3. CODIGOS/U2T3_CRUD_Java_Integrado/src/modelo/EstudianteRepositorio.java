package modelo;

import modelo.composite.ActividadEvaluada;
import modelo.composite.ComponenteEvaluacion;
import modelo.composite.EvaluacionCompuesta;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Repositorio de persistencia en archivo plano (migrado desde EstudianteRepositorio.cpp).
 *
 * Mantiene compatibilidad con el formato de comillas escapadas de la version C++
 * e incorpora la persistencia de email, notas del 1er, 2do y 3er parcial, rubros
 * del arbol Composite, banderas de Decorator y nota de supletorio (State).
 */
public class EstudianteRepositorio {
    private final Path rutaArchivo;

    public EstudianteRepositorio() {
        this("datos/estudiantes.txt");
    }

    public EstudianteRepositorio(String rutaArchivo) {
        if (rutaArchivo == null || rutaArchivo.trim().isEmpty()) {
            throw new IllegalArgumentException("La ruta del archivo de datos no puede quedar vacia.");
        }
        this.rutaArchivo = Paths.get(rutaArchivo);
    }

    public Path getRutaArchivo() {
        return rutaArchivo;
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

    private String convertirIdAntiguo(String id) {
        if (id.startsWith("L00-") && id.length() > 4) {
            String num = id.substring(4);
            boolean soloDigitos = !num.isEmpty();
            for (int i = 0; i < num.length(); i++) {
                if (!Character.isDigit(num.charAt(i))) {
                    soloDigitos = false;
                    break;
                }
            }
            if (soloDigitos && num.length() <= 6) {
                return "L00" + "0".repeat(6 - num.length()) + num;
            }
        }
        return id;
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

    private String serializarRubros(Estudiante est) {
        StringBuilder sb = new StringBuilder();
        for (int p = 1; p <= 3; p++) {
            if (p > 1) {
                sb.append(';');
            }
            sb.append(p).append(':');
            EvaluacionCompuesta comp = est.getParcial(p);
            List<ComponenteEvaluacion> hijos = comp.getComponentes();
            for (int i = 0; i < hijos.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                ComponenteEvaluacion h = hijos.get(i);
                String nombreCodificado = URLEncoder.encode(h.getNombre(), StandardCharsets.UTF_8);
                sb.append(String.format(Locale.US, "%s=%.2f@%.4f", nombreCodificado, h.calcularNota(), h.getPeso()));
            }
        }
        return sb.toString();
    }

    private void deserializarRubros(Estudiante est, String cadenaRubros) {
        if (cadenaRubros == null || cadenaRubros.isEmpty()) {
            return;
        }
        String[] bloques = cadenaRubros.split(";");
        for (String bloque : bloques) {
            int sepParcial = bloque.indexOf(':');
            if (sepParcial <= 0) {
                continue;
            }
            int numParcial = Integer.parseInt(bloque.substring(0, sepParcial));
            String contenido = bloque.substring(sepParcial + 1);
            if (contenido.isEmpty()) {
                continue;
            }
            EvaluacionCompuesta parcialComp = new EvaluacionCompuesta("Parcial " + numParcial, 1.0);
            String[] items = contenido.split(",");
            for (String item : items) {
                int eq = item.indexOf('=');
                int at = item.indexOf('@');
                if (eq > 0 && at > eq) {
                    String nombre = URLDecoder.decode(item.substring(0, eq), StandardCharsets.UTF_8);
                    double nota = Double.parseDouble(item.substring(eq + 1, at));
                    double peso = Double.parseDouble(item.substring(at + 1));
                    parcialComp.agregar(new ActividadEvaluada(nombre, nota, peso));
                }
            }
            if (!parcialComp.estaVacia()) {
                est.asignarEvaluacionParcial(numParcial, parcialComp);
            }
        }
    }

    private Estudiante leerRegistro(String linea, int numeroLinea) {
        List<String> campos;
        try {
            campos = leerCampos(linea);
        } catch (Exception e) {
            throw new IllegalStateException(
                "Registro invalido en " + rutaArchivo + ", linea " + numeroLinea + "."
            );
        }

        if (campos.isEmpty()) {
            throw new IllegalStateException("Registro vacio en linea " + numeroLinea);
        }

        String id = convertirIdAntiguo(campos.get(0));
        if (!Estudiante.esIdValido(id)) {
            throw new IllegalStateException(
                "ID invalido en " + rutaArchivo + ", linea " + numeroLinea + "."
            );
        }

        // Compatibilidad con formato legado de 4 campos de la version C++
        if (campos.size() == 4) {
            String nombres = campos.get(1);
            String apellidos = campos.get(2);
            String posibleEmail = campos.get(3);
            String email = Estudiante.esEmailValido(posibleEmail)
                ? posibleEmail
                : id.toLowerCase(Locale.ROOT) + "@migrado.edu.ec";
            Estudiante est = new Estudiante(id, apellidos, nombres, email, 0.0, 0.0, 0.0);
            est.evaluarEstado();
            return est;
        }

        // Formato extendido completo (12 campos):
        // 0:id, 1:apellidos, 2:nombres, 3:email, 4:p1, 5:p2, 6:p3,
        // 7:asistencia, 8:proyecto, 9:penalizacion, 10:supletorio, 11:rubros
        if (campos.size() >= 7) {
            String apellidos = campos.get(1);
            String nombres = campos.get(2);
            String email = campos.get(3);
            double p1 = Double.parseDouble(campos.get(4));
            double p2 = Double.parseDouble(campos.get(5));
            double p3 = Double.parseDouble(campos.get(6));

            Estudiante est = new Estudiante(id, apellidos, nombres, email, p1, p2, p3);
            if (campos.size() >= 10) {
                est.setAsistenciaDestacada(Boolean.parseBoolean(campos.get(7)));
                est.setProyectoIntegrador(Boolean.parseBoolean(campos.get(8)));
                est.setPenalizacionAcumulada(Double.parseDouble(campos.get(9)));
            }
            if (campos.size() >= 11 && !"NONE".equalsIgnoreCase(campos.get(10))) {
                est.setNotaSupletorio(Double.parseDouble(campos.get(10)));
            }
            if (campos.size() >= 12) {
                deserializarRubros(est, campos.get(11));
            }
            est.evaluarEstado();
            return est;
        }

        throw new IllegalStateException(
            "Numero de columnas invalido en " + rutaArchivo + ", linea " + numeroLinea + "."
        );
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
                if (limpia.isEmpty()) {
                    continue;
                }
                estudiantes.add(leerRegistro(limpia, numLinea));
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
                String supletorio = est.getNotaSupletorio() == null
                    ? "NONE"
                    : String.format(Locale.US, "%.2f", est.getNotaSupletorio());
                String linea = String.format(
                    Locale.US,
                    "%s %s %s %s %.2f %.2f %.2f %b %b %.2f %s %s",
                    est.getId(),
                    entreComillas(est.getApellidos()),
                    entreComillas(est.getNombres()),
                    entreComillas(est.getEmail()),
                    est.getNotaParcial(1),
                    est.getNotaParcial(2),
                    est.getNotaParcial(3),
                    est.isAsistenciaDestacada(),
                    est.isProyectoIntegrador(),
                    est.getPenalizacionAcumulada(),
                    supletorio,
                    entreComillas(serializarRubros(est))
                );
                lineas.add(linea);
            }
            Files.write(rutaArchivo, lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo escribir en el archivo: " + rutaArchivo, e);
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

