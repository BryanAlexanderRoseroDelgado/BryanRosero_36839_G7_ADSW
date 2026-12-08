package modelo.iterator;

/**
 * [PATRON ITERATOR - Participante: Aggregate (Agregado)]
 *
 * Define metodos fabrica para crear distintos iteradores especializados sobre
 * el catalogo de estudiantes (todos, por estado academico, por resultado o ranking).
 */
public interface ColeccionEstudiantes {

    IteradorEstudiantes crearIteradorTodos();

    IteradorEstudiantes crearIteradorPorEstado(String nombreEstado);

    IteradorEstudiantes crearIteradorPorResultado(String resultado);

    IteradorEstudiantes crearIteradorRanking();

    int getTotal();
}

