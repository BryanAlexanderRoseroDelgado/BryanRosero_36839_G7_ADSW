package modelo.iterator;

import modelo.Estudiante;

/**
 * [PATRON ITERATOR - Participante: Iterator (Iterador)]
 *
 * Interfaz de recorrido uniforme sobre colecciones de estudiantes sin exponer
 * su estructura interna de almacenamiento ni duplicar logica de filtrado/ordenamiento.
 */
public interface IteradorEstudiantes {

    /**
     * Indica si quedan elementos por recorrer segun el criterio del iterador.
     */
    boolean tieneSiguiente();

    /**
     * Retorna el siguiente estudiante y avanza el cursor interno.
     */
    Estudiante siguiente();

    /**
     * Reinicia el cursor al inicio del recorrido.
     */
    void reiniciar();
}

