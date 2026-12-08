package comando;

import receptor.EstudianteRepositorio;

/**
 * [Patrón Command - ConcreteCommand]
 * Encapsula la petición de eliminación de un estudiante por su código único.
 */
public class EliminarComando implements Comando {
    private final EstudianteRepositorio repositorio;
    private final String codigo;

    public EliminarComando(EstudianteRepositorio repositorio, String codigo) {
        this.repositorio = repositorio;
        this.codigo = codigo;
    }

    @Override
    public void ejecutar() {
        // Ejecuta la baja física en el Receptor
        boolean ok = repositorio.eliminar(codigo);
        if (!ok) {
            throw new IllegalArgumentException("No se pudo eliminar. Código no encontrado: " + codigo);
        }
    }
}