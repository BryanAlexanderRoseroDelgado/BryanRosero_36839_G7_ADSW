package decorator;

import componente.IEstudianteServicio;
import modelo.Estudiante;
import java.util.List;

public abstract class EstudianteDecorador implements IEstudianteServicio {
    protected final IEstudianteServicio envuelto;

    public EstudianteDecorador(IEstudianteServicio envuelto) {
        this.envuelto = envuelto;
    }

    @Override
    public void registrar(String codigo, String nombres, String apellidos, String correo, String p1Str, String p2Str, String p3Str) {
        envuelto.registrar(codigo, nombres, apellidos, correo, p1Str, p2Str, p3Str);
    }

    @Override
    public void actualizar(String codigo, String nombres, String apellidos, String correo, String p1Str, String p2Str, String p3Str) {
        envuelto.actualizar(codigo, nombres, apellidos, correo, p1Str, p2Str, p3Str);
    }

    @Override
    public void eliminar(String codigo) {
        envuelto.eliminar(codigo);
    }

    @Override
    public List<Estudiante> listarTodos() {
        return envuelto.listarTodos();
    }
}