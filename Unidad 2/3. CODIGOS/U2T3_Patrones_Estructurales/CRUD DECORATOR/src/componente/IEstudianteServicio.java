package componente;

import modelo.Estudiante;
import java.util.List;

public interface IEstudianteServicio {
    void registrar(String codigo, String nombres, String apellidos, String correo, String p1Str, String p2Str, String p3Str);
    void actualizar(String codigo, String nombres, String apellidos, String correo, String p1Str, String p2Str, String p3Str);
    void eliminar(String codigo);
    List<Estudiante> listarTodos();
}