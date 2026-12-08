package compuesto;

import java.util.List;

public interface ComponenteAcademico {
    String getNombreComponente();
    double obtenerPromedio();
    int contarEstudiantes();
    List<Estudiante> obtenerEstudiantes();
}