package patron;

import modelo.Estudiante;

public class IteradorReprobados implements IteradorEstudiante {
    private RegistroEstudiantes registro;
    private int posicion = 0;

    public IteradorReprobados(RegistroEstudiantes registro) {
        this.registro = registro;
        avanzar();
    }

    private void avanzar() {
        while (posicion < registro.tamano() && registro.obtener(posicion).estaAprobado()) {
            posicion++;
        }
    }

    @Override
    public boolean haySiguiente() {
        return posicion < registro.tamano();
    }

    @Override
    public Estudiante siguiente() {
        Estudiante actual = registro.obtener(posicion++);
        avanzar();
        return actual;
    }
}
