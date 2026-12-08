package patron;

import modelo.Estudiante;

public interface ColeccionEstudiantes {
    void registrar(Estudiante estudiante);
    Estudiante consultar(String id);
    void actualizar(Estudiante estudiante);
    void eliminar(String id);
    IteradorEstudiante crearIterador();
    IteradorEstudiante crearIteradorReprobados();
}

