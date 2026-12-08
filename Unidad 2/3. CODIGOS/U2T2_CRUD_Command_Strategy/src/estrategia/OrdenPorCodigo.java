package estrategia;

import modelo.Estudiante;
import java.util.Comparator;
import java.util.List;

/**
 * [Patrón Strategy - ConcreteStrategy]
 * Estrategia concreta que ordena a los estudiantes alfabéticamente por su código L00XXXXXX.
 */
public class OrdenPorCodigo implements EstrategiaOrdenamiento {

    @Override
    public void ordenar(List<Estudiante> estudiantes) {
        estudiantes.sort(Comparator.comparing(Estudiante::getCodigo, String.CASE_INSENSITIVE_ORDER));
    }

    @Override
    public String getNombre() {
        return "Código (L00...)";
    }

    @Override
    public String toString() {
        return getNombre();
    }
}

