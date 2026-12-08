package modelo.state;

import modelo.Estudiante;

/**
 * [PATRON STATE - Participante: State (Estado)]
 *
 * Representa el estado del resultado academico del estudiante en funcion
 * del promedio calculado de las tres notas parciales (P1, P2, P3).
 */
public interface EstadoResultado {
    double NOTA_MINIMA_APROBACION = 14.0;

    /**
     * Retorna "APROBADO" si promedio >= 14.00 o "NO APROBADO" en caso contrario.
     */
    String getResultado();

    /**
     * Indica si el estudiante aprobo segun la regla institucional.
     */
    boolean esAprobado();

    /**
     * Devuelve un mensaje descriptivo acorde al estado actual.
     */
    String obtenerDetalle(Estudiante estudiante);

    /**
     * Evalua el promedio actual y realiza la transicion entre EstadoAprobado y EstadoNoAprobado.
     */
    void evaluarTransicion(Estudiante estudiante);
}

