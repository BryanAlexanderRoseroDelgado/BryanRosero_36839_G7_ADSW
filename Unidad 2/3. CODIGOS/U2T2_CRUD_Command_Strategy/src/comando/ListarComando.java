package comando;

import estrategia.EstrategiaOrdenamiento;
import modelo.Estudiante;
import receptor.EstudianteRepositorio;
import java.util.List;
import java.util.function.Consumer;

/**
 * [Patrón Command - ConcreteCommand] y [Patrón Strategy - Contexto]
 * Encapsula la consulta de estudiantes en el Receptor y aplica dinámicamente
 * la estrategia de ordenamiento seleccionada antes de enviar la lista a la vista.
 */
public class ListarComando implements Comando {
    private final EstudianteRepositorio repositorio;
    private final EstrategiaOrdenamiento estrategiaOrden;
    private final Consumer<List<Estudiante>> callbackVista;

    // Constructor por defecto sin ordenamiento específico (orden del archivo)
    public ListarComando(EstudianteRepositorio repositorio, Consumer<List<Estudiante>> callbackVista) {
        this(repositorio, null, callbackVista);
    }

    // Constructor que combina Command con Strategy para ordenar según el criterio activo
    public ListarComando(EstudianteRepositorio repositorio, EstrategiaOrdenamiento estrategiaOrden, Consumer<List<Estudiante>> callbackVista) {
        this.repositorio = repositorio;
        this.estrategiaOrden = estrategiaOrden;
        this.callbackVista = callbackVista;
    }

    @Override
    public void ejecutar() {
        // 1. Pide los datos al Receptor (Patrón Command)
        List<Estudiante> estudiantes = repositorio.listarTodos();
        // 2. Aplica el algoritmo de ordenamiento elegido sin usar if/switch (Patrón Strategy)
        if (estrategiaOrden != null) {
            estrategiaOrden.ordenar(estudiantes);
        }
        // 3. Envía la lista ordenada a la vista mediante callback
        callbackVista.accept(estudiantes);
    }
}