package modelo.reportes;

import modelo.Estudiante;
import java.util.List;
import java.util.Locale;

/**
 * [PATRON DECORATOR - Participante: ConcreteComponent]
 * Genera el cuerpo tabular base del reporte de estudiantes.
 */
public class ReporteTablaBase implements ReporteEstudiantes {

    @Override
    public String generar(List<Estudiante> estudiantes, String criterio) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-10s %-16s %-16s %6s %6s %6s %8s %-12s%n",
            "ID", "APELLIDOS", "NOMBRES", "P1", "P2", "P3", "PROM.", "RESULTADO"));
        sb.append("-".repeat(88)).append('\n');

        if (estudiantes.isEmpty()) {
            sb.append("(Sin estudiantes registrados para el criterio: ").append(criterio).append(")\n");
            return sb.toString();
        }

        for (Estudiante e : estudiantes) {
            sb.append(String.format(
                Locale.US,
                "%-10s %-16s %-16s %6.2f %6.2f %6.2f %8.2f %-12s%n",
                e.getId(),
                recortar(e.getApellidos(), 16),
                recortar(e.getNombres(), 16),
                e.getNotaP1(),
                e.getNotaP2(),
                e.getNotaP3(),
                e.getPromedio(),
                e.getResultado()
            ));
        }
        return sb.toString();
    }

    private static String recortar(String texto, int max) {
        return texto.length() <= max ? texto : texto.substring(0, max - 1) + ".";
    }
}

