package patron;

import modelo.Estudiante;
import java.util.ArrayList;
import java.util.List;

public class RegistroEstudiantes implements ColeccionEstudiantes {
    private List<Estudiante> estudiantes = new ArrayList<>();

    @Override
    public void registrar(Estudiante estudiante) {
        for (Estudiante e : estudiantes) {
            if (e.getId().equalsIgnoreCase(estudiante.getId())) {
                throw new IllegalArgumentException("El ID ya existe: " + estudiante.getId());
            }
        }
        estudiantes.add(estudiante);
    }

    @Override
    public Estudiante consultar(String id) {
        for (Estudiante e : estudiantes) {
            if (e.getId().equalsIgnoreCase(id)) return e;
        }
        return null;
    }

    @Override
    public void actualizar(Estudiante estudiante) {
        for (int i = 0; i < estudiantes.size(); i++) {
            if (estudiantes.get(i).getId().equalsIgnoreCase(estudiante.getId())) {
                estudiantes.set(i, estudiante);
                return;
            }
        }
    }

    @Override
    public void eliminar(String id) {
        estudiantes.removeIf(e -> e.getId().equalsIgnoreCase(id));
    }

    int tamano() { return estudiantes.size(); }
    Estudiante obtener(int i) { return estudiantes.get(i); }

    @Override
    public IteradorEstudiante crearIterador() {
        return new IteradorRegistro(this);
    }

    @Override
    public IteradorEstudiante crearIteradorReprobados() {
        return new IteradorReprobados(this);
    }
}
