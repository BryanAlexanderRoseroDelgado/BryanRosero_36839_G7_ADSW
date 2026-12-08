package modelo.mediator;

import modelo.Estudiante;
import modelo.iterator.CatalogoEstudiantes;
import modelo.iterator.IteradorEstudiantes;

import java.util.List;

/**
 * [PATRON MEDIATOR - Participante: ConcreteColleague (Colega Concreto)]
 *
 * Construye los iteradores del catalogo estudiantil sin acoplar la vista
 * a la implementacion del repositorio.
 */
public class CatalogoColleague extends ColegaSistema {

    @Override
    public String getNombre() {
        return "CatalogoIterator";
    }

    public IteradorEstudiantes crearIterador(List<Estudiante> datos, String criterio) {
        CatalogoEstudiantes catalogo = new CatalogoEstudiantes(datos);
        return switch (criterio) {
            case "APROBADO" -> catalogo.crearIteradorPorResultado("APROBADO");
            case "NO APROBADO" -> catalogo.crearIteradorPorResultado("NO APROBADO");
            case "RANKING" -> catalogo.crearIteradorRanking();
            default -> catalogo.crearIteradorTodos();
        };
    }
}

