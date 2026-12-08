package modelo.reportes;

import modelo.Estudiante;
import java.util.List;

/**
 * [PATRON DECORATOR - Participante: Decorator]
 * Envuelve un ReporteEstudiantes para agregar secciones opcionales al reporte.
 */
public abstract class ReporteDecorador implements ReporteEstudiantes {
    protected final ReporteEstudiantes envuelto;

    protected ReporteDecorador(ReporteEstudiantes envuelto) {
        this.envuelto = envuelto;
    }

    @Override
    public String generar(List<Estudiante> estudiantes, String criterio) {
        return envuelto.generar(estudiantes, criterio);
    }
}

