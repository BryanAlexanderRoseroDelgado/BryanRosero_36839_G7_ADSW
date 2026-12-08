package modelo.iterator;

/**
 * [PATRON ITERATOR - Participante: Aggregate (Agregado)]
 */
public interface ColeccionEstudiantes {
    IteradorEstudiantes crearIteradorTodos();
    IteradorEstudiantes crearIteradorPorResultado(String resultado);
    IteradorEstudiantes crearIteradorRanking();
    int getTotal();
}

