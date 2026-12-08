package modelo.reportes;

import modelo.Estudiante;
import java.util.List;

/**
 * Contrato comun para generar el texto del reporte de estudiantes.
 */
public interface ReporteEstudiantes {
    String generar(List<Estudiante> estudiantes, String criterio);
}

