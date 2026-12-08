package patron;

import modelo.Estudiante;

public class EstadoAprobado implements EstadoEstudiante {

    @Override
    public void evaluar(Estudiante estudiante) {
        // Regla B2: no repite formula ni umbral; solo consulta alcanzaMinimo()
        if (!estudiante.alcanzaMinimo()) {
            estudiante.cambiarEstado(new EstadoNoAprobado());
        }
    }

    @Override
    public String obtenerResultado() {
        return "Aprobado";
    }
}

