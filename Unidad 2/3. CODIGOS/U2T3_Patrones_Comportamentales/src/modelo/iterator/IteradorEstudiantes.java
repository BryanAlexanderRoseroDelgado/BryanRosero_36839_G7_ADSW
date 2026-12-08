package modelo.iterator;

import modelo.Estudiante;

/**
 * [PATRON ITERATOR - Participante: Iterator (Iterador)]
 */
public interface IteradorEstudiantes {
    boolean tieneSiguiente();
    Estudiante siguiente();
    void reiniciar();
}

