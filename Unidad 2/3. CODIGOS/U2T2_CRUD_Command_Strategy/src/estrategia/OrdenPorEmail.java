package estrategia;

import modelo.Estudiante;
import java.util.Comparator;
import java.util.List;

/**
 * [Patrón Strategy - ConcreteStrategy]
 * Estrategia concreta que ordena a los estudiantes alfabéticamente por su correo electrónico.
 */
public class OrdenPorEmail implements EstrategiaOrdenamiento {

    @Override
    public void ordenar(List<Estudiante> estudiantes) {
        estudiantes.sort(Comparator.comparing(Estudiante::getCorreo, String.CASE_INSENSITIVE_ORDER));
    }

    @Override
    public String getNombre() {
        return "Email (A-Z)";
    }

    @Override
    public String toString() {
        return getNombre();
    }
}

