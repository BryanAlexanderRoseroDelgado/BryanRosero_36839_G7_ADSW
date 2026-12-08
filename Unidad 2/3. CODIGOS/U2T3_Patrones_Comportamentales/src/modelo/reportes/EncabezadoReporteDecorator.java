package modelo.reportes;

import modelo.Estudiante;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * [PATRON DECORATOR - Participante: ConcreteDecorator]
 * Agrega encabezado institucional con criterio y fecha al reporte.
 */
public class EncabezadoReporteDecorator extends ReporteDecorador {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public EncabezadoReporteDecorator(ReporteEstudiantes envuelto) {
        super(envuelto);
    }

    @Override
    public String generar(List<Estudiante> estudiantes, String criterio) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================================================================\n");
        sb.append("                     REPORTE ACADEMICO DE ESTUDIANTES Y CALIFICACIONES                  \n");
        sb.append("Criterio (Iterator): ").append(criterio)
          .append(" | Emitido: ").append(LocalDateTime.now().format(FORMATO)).append('\n');
        sb.append("========================================================================================\n");
        sb.append(super.generar(estudiantes, criterio));
        return sb.toString();
    }
}

