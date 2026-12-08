package comando;

import receptor.EstudianteRepositorio;

/**
 * [Patrón Command - ConcreteCommand]
 * Encapsula la acción de registrar un nuevo estudiante junto con su ID único
 * y datos obligatorios, delegando la validación y guardado al Receptor.
 */
public class RegistrarComando implements Comando {
    private final EstudianteRepositorio repositorio;
    private final String codigo;
    private final String nombres;
    private final String apellidos;
    private final String correo;

    public RegistrarComando(EstudianteRepositorio repositorio, String codigo, String nombres,
                            String apellidos, String correo) {
        this.repositorio = repositorio;
        this.codigo = codigo;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.correo = correo;
    }

    @Override
    public void ejecutar() {
        // Llama al método del Receptor encargado de validar formato, unicidad y guardar en disco
        repositorio.registrar(codigo, nombres, apellidos, correo);
    }
}
