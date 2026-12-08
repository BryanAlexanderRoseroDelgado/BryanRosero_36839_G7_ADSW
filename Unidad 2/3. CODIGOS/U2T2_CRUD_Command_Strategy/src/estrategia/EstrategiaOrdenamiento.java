package estrategia;

import modelo.Estudiante;
import java.util.List;

/**
 * [Patrón Strategy - Interfaz Strategy]
 * Define el contrato común para ordenar la lista de estudiantes bajo distintos criterios.
 * Gracias a esta interfaz, ListarComando y PantallaPrincipal pueden cambiar la forma
 * de ordenar la tabla sin modificar su código ni usar condicionales if/switch.
 */
public interface EstrategiaOrdenamiento {
    void ordenar(List<Estudiante> estudiantes);
    String getNombre();
}

