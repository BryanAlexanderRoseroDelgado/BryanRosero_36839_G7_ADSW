package fachada;

import modelo.Estudiante;
import subsistema.CalculadoraAcademica;
import subsistema.GeneradorCodigo;
import subsistema.RepositorioTXT;
import subsistema.ValidadorNotas;

import java.util.List;

public class EstudianteFachada {
    private final ValidadorNotas validador;
    private final CalculadoraAcademica calculadora;
    private final GeneradorCodigo generadorCodigo;
    private final RepositorioTXT repositorio;

    public EstudianteFachada() {
        this.validador = new ValidadorNotas();
        this.calculadora = new CalculadoraAcademica();
        this.generadorCodigo = new GeneradorCodigo();
        this.repositorio = new RepositorioTXT();
    }

    public void registrarEstudiante(String codigoIngresado, String nombres, String apellidos, String correo,
                                    String p1Str, String p2Str, String p3Str) {
        // 1. Subsistema de validación
        String codigo = validador.validarCodigo(codigoIngresado);
        validador.validarDatosPersonales(nombres, apellidos, correo);
        double p1 = validador.validarYNormalizarNota(p1Str, "Parcial 1");
        double p2 = validador.validarYNormalizarNota(p2Str, "Parcial 2");
        double p3 = validador.validarYNormalizarNota(p3Str, "Parcial 3");

        // 2. Subsistema de cálculo académico
        double promedio = calculadora.calcularPromedio(p1, p2, p3);
        String estado = calculadora.determinarEstado(promedio);

        // 3. Subsistema de verificación de código único
        List<Estudiante> actuales = repositorio.leerTodos();
        generadorCodigo.validarCodigoUnico(codigo, actuales);

        // 4. Subsistema de persistencia
        Estudiante nuevo = new Estudiante(
                codigo, nombres.trim(), apellidos.trim(), correo.trim(),
                p1, p2, p3, promedio, estado
        );
        repositorio.agregar(nuevo);
    }

    public void actualizarEstudiante(String codigo, String nombres, String apellidos, String correo,
                                     String p1Str, String p2Str, String p3Str) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Seleccione un estudiante de la tabla para actualizar.");
        }

        // 1. Subsistema de validación
        validador.validarDatosPersonales(nombres, apellidos, correo);
        double p1 = validador.validarYNormalizarNota(p1Str, "Parcial 1");
        double p2 = validador.validarYNormalizarNota(p2Str, "Parcial 2");
        double p3 = validador.validarYNormalizarNota(p3Str, "Parcial 3");

        // 2. Subsistema de cálculo académico
        double promedio = calculadora.calcularPromedio(p1, p2, p3);
        String estado = calculadora.determinarEstado(promedio);

        // 3. Subsistema de persistencia
        List<Estudiante> lista = repositorio.leerTodos();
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
        repositorio.guardarTodos(lista);
    }

    public void eliminarEstudiante(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Seleccione un estudiante de la tabla para eliminar.");
        }

        List<Estudiante> lista = repositorio.leerTodos();
        boolean eliminado = lista.removeIf(est -> est.getCodigo().equals(codigo.trim()));

        if (!eliminado) {
            throw new IllegalArgumentException("No se pudo eliminar. Código no encontrado: " + codigo);
        }
        repositorio.guardarTodos(lista);
    }

    public List<Estudiante> listarEstudiantes() {
        return repositorio.leerTodos();
    }
}