package modelo.state;

import modelo.Estudiante;
import modelo.composite.ComponenteEvaluacion;

/**
 * [PATRON STATE - Participante: State (Estado)]
 *
 * Define el contrato de comportamiento academico del estudiante segun su ciclo
 * de evaluacion (sin calificar, en curso, aprobado, en supletorio o reprobado).
 *
 * Justificacion: Cada fase academica habilita o restringe operaciones distintas
 * (por ejemplo, solo en EstadoSupletorio se permite registrar nota de recuperacion;
 * solo en EstadoAprobado se emite certificado de aprobacion). Encapsular cada fase
 * como objeto evita cadenas extensas de condicionales if/switch en el controlador.
 */
public interface EstadoAcademico {
    double NOTA_APROBACION = 14.0;
    double NOTA_MINIMA_SUPLETORIO = 9.0;

    /**
     * Nombre legible del estado actual.
     */
    String getNombreEstado();

    /**
     * Registra o actualiza un parcial (1, 2 o 3) respetando las reglas del estado actual.
     */
    void registrarParcial(Estudiante estudiante, int numeroParcial, ComponenteEvaluacion evaluacion);

    /**
     * Registra la nota de recuperacion/supletorio si el estado actual lo permite.
     */
    void aplicarRecuperacion(Estudiante estudiante, double notaSupletorio);

    /**
     * Indica si el estudiante cumple los requisitos para certificado de aprobacion.
     */
    boolean puedeGenerarCertificado();

    /**
     * Devuelve un diagnostico academico contextualizado al estado actual.
     */
    String obtenerDiagnostico(Estudiante estudiante);

    /**
     * Evalua las calificaciones del estudiante y ejecuta la transicion al estado correspondiente.
     */
    void evaluarTransicion(Estudiante estudiante);
}

