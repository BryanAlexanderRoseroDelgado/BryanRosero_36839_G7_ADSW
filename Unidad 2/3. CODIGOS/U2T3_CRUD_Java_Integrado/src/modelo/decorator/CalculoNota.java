package modelo.decorator;

import modelo.Estudiante;

/**
 * [PATRON DECORATOR - Participante: Component (Componente)]
 *
 * Define la operacion para calcular la nota final de un estudiante y generar
 * la explicacion paso a paso de los ajustes aplicados.
 *
 * Justificacion: Permite apilar dinamicamente reglas academicas (bonos por
 * asistencia, proyecto integrador, penalizaciones, mencion de honor) sobre el
 * promedio base sin modificar la clase Estudiante ni crear subclases por cada combinacion.
 */
public interface CalculoNota {

    /**
     * Calcula la nota final ajustada (acotada al rango institucional [0.0, 20.0]).
     */
    double calcularNotaFinal(Estudiante estudiante);

    /**
     * Describe paso a paso la composicion del calculo aplicado.
     */
    String describirCalculo(Estudiante estudiante);
}

