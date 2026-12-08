package estrategia;

import modelo.Estudiante;
import java.util.Comparator;
import java.util.List;

/**
 * [Patrón Strategy - ConcreteStrategy]
 * Estrategia concreta que ordena a los estudiantes alfabéticamente por apellidos y luego nombres.
 */
public class OrdenPorApellidos implements EstrategiaOrdenamiento {

    @Override
    public void ordenar(List<Estudiante> estudiantes) {
        estudiantes.sort(
            Comparator.comparing(Estudiante::getApellidos, String.CASE_INSENSITIVE_ORDER)
                      .thenComparing(Estudiante::getNombres, String.CASE_INSENSITIVE_ORDER)
        );
    }

    @Override
    public String getNombre() {
        return "Apellidos (A-Z)";
    }

    @Override
    public String toString() {
        return getNombre();
    }
}

