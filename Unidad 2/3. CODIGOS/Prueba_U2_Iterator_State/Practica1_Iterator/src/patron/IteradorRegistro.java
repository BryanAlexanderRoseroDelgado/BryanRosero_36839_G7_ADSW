package patron;

import modelo.Estudiante;

public class IteradorRegistro implements IteradorEstudiante {
    private RegistroEstudiantes registro;
    private int posicion = 0;

    public IteradorRegistro(RegistroEstudiantes registro) {
        this.registro = registro;
    }

    @Override
    public boolean haySiguiente() {
        return posicion < registro.tamano();
    }

    @Override
    public Estudiante siguiente() {
        return registro.obtener(posicion++);
    }
}
