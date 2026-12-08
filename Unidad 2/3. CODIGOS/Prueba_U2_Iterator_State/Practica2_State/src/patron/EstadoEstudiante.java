package patron;

import modelo.Estudiante;

public interface EstadoEstudiante {
    void evaluar(Estudiante estudiante);
    String obtenerResultado();
}

