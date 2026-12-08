package comando;

import receptor.EstudianteRepositorio;

/**
 * [Patrón Command - ConcreteCommand]
 * Encapsula la solicitud de actualización de un estudiante identificado por su código.
 */
public class ActualizarComando implements Comando {
    private final EstudianteRepositorio repositorio;
    private final String codigo;
    private final String nombres;
    private final String apellidos;
    private final String correo;

    public ActualizarComando(EstudianteRepositorio repositorio, String codigo, String nombres,
                             String apellidos, String correo) {
        this.repositorio = repositorio;
        this.codigo = codigo;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.correo = correo;
    }

    @Override
    public void ejecutar() {
        // Delega la modificación al Receptor y valida si el registro existía
        boolean ok = repositorio.actualizar(codigo, nombres, apellidos, correo);
        if (!ok) {
            throw new IllegalArgumentException("No se encontró un estudiante con el código: " + codigo);
        }
    }
}
