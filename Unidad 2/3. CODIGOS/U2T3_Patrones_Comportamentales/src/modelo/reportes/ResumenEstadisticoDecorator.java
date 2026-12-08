package modelo.reportes;

import modelo.Estudiante;
import java.util.List;
import java.util.Locale;

/**
 * [PATRON DECORATOR - Participante: ConcreteDecorator]
 * Agrega al final del reporte el conteo de aprobados, no aprobados y promedio general.
 */
public class ResumenEstadisticoDecorator extends ReporteDecorador {

    public ResumenEstadisticoDecorator(ReporteEstudiantes envuelto) {
        super(envuelto);
    }

    @Override
    public String generar(List<Estudiante> estudiantes, String criterio) {
        String base = super.generar(estudiantes, criterio);
        int total = estudiantes.size();
        int aprobados = 0;
        double sumaPromedios = 0.0;

        for (Estudiante e : estudiantes) {
            if ("APROBADO".equals(e.getResultado())) {
                aprobados++;
            }
            sumaPromedios += e.getPromedio();
        }
        int noAprobados = total - aprobados;
        double promedioGeneral = total > 0 ? sumaPromedios / total : 0.0;

        StringBuilder sb = new StringBuilder(base);
        sb.append("-".repeat(88)).append('\n');
        sb.append(String.format(
            Locale.US,
            "RESUMEN: Total=%d | Aprobados=%d | No Aprobados=%d | Promedio General=%.2f/20%n",
            total, aprobados, noAprobados, promedioGeneral
        ));
        sb.append("========================================================================================\n");
        return sb.toString();
    }
}

