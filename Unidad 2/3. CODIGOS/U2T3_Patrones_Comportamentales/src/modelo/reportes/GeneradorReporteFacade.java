package modelo.reportes;

import modelo.Estudiante;
import modelo.iterator.IteradorEstudiantes;
import modelo.mediator.CentralAcademicaMediator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * [PATRON FACADE - Participante: Facade (Fachada de Reportes)]
 *
 * Unifica en un solo punto la generacion confiable de reportes:
 * 1. Obtiene los registros filtrados u ordenados mediante Iterator (CatalogoEstudiantes).
 * 2. Construye en orden fijo la cadena Decorator (tabla + encabezado + resumen).
 * 3. Exporta de forma segura el resultado a un archivo de texto si se solicita.
 */
public class GeneradorReporteFacade {
    private final CentralAcademicaMediator mediador;
    private final Path rutaSalida;

    public GeneradorReporteFacade(CentralAcademicaMediator mediador) {
        this(mediador, Paths.get("datos", "reporte_estudiantes.txt"));
    }

    public GeneradorReporteFacade(CentralAcademicaMediator mediador, Path rutaSalida) {
        this.mediador = mediador;
        this.rutaSalida = rutaSalida;
    }

    public String generarReporte(String criterio, boolean conEncabezado, boolean conResumen) {
        IteradorEstudiantes iterador = mediador.crearIterador(criterio);
        List<Estudiante> lista = new ArrayList<>();
        while (iterador.tieneSiguiente()) {
            lista.add(iterador.siguiente());
        }

        ReporteEstudiantes reporte = new ReporteTablaBase();
        if (conEncabezado) {
            reporte = new EncabezadoReporteDecorator(reporte);
        }
        if (conResumen) {
            reporte = new ResumenEstadisticoDecorator(reporte);
        }
        return reporte.generar(lista, criterio);
    }

    public Path exportarReporteTXT(String criterio, boolean conEncabezado, boolean conResumen) {
        String contenido = generarReporte(criterio, conEncabezado, conResumen);
        try {
            if (rutaSalida.getParent() != null) {
                Files.createDirectories(rutaSalida.getParent());
            }
            Files.writeString(rutaSalida, contenido, StandardCharsets.UTF_8);
            return rutaSalida;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo exportar el reporte: " + e.getMessage(), e);
        }
    }
}

