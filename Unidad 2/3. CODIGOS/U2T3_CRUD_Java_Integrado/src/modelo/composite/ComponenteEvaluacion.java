package modelo.composite;

/**
 * [PATRON COMPOSITE - Participante: Component (Componente)]
 *
 * Interfaz comun para representar tanto actividades individuales evaluadas (hojas)
 * como agrupaciones jerarquicas de calificaciones (parciales y consolidado semestral).
 *
 * Justificacion: Permite tratar de manera uniforme una nota directa ingresada en un
 * parcial y un parcial desglosado en multiples rubros ponderados (talleres, pruebas, examen),
 * evitando condicionales en el calculo recursivo de promedios y reportes.
 */
public interface ComponenteEvaluacion {

    /**
     * Nombre descriptivo de la actividad o grupo de evaluacion.
     */
    String getNombre();

    /**
     * Calcula la nota sobre 20.0. En hojas retorna su calificacion directa;
     * en compuestos calcula el promedio ponderado recursivo de sus hijos.
     */
    double calcularNota();

    /**
     * Peso relativo del componente dentro de su evaluacion padre.
     */
    double getPeso();

    /**
     * Indica si el nodo es una agrupacion compuesta o una hoja simple.
     */
    boolean esCompuesto();

    /**
     * Genera una representacion jerarquica indentada de la calificacion.
     */
    String generarDetalle(int nivel);
}

