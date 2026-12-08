package patron;

import modelo.Estudiante;

public interface IteradorEstudiante {
    boolean haySiguiente();
    Estudiante siguiente();
}

