package patron;

import modelo.Estudiante;

public class EstadoNoAprobado implements EstadoEstudiante {

    @Override
    public void evaluar(Estudiante estudiante) {
        // Regla B2: no repite formula ni umbral; solo consulta alcanzaMinimo()
        if (estudiante.alcanzaMinimo()) {
            estudiante.cambiarEstado(new EstadoAprobado());
        }
    }

    @Override
    public String obtenerResultado() {
        return "No aprobado";
    }
}

