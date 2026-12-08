import modelo.Estudiante;
import modelo.iterator.IteradorEstudiantes;
import modelo.mediator.CentralAcademicaMediator;
import modelo.reportes.GeneradorReporteFacade;
import modelo.state.EstadoAprobado;
import modelo.state.EstadoNoAprobado;
import vista.ConsolaView;
import vista.PanelEstudiantes;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PruebasTresPatrones {
    private static int aserciones = 0;

    private static void verificar(boolean condicion, String msg) {
        aserciones++;
        if (!condicion) {
            throw new AssertionError("FALLO #" + aserciones + ": " + msg);
        }
    }

    private static void verificarCerca(double esperado, double actual, String msg) {
        verificar(Math.abs(esperado - actual) < 0.001, msg + " (esperado=" + esperado + ", actual=" + actual + ")");
    }

    private static void verificarError(Runnable r, String msg) {
        aserciones++;
        try {
            r.run();
        } catch (IllegalArgumentException e) {
            return;
        }
        throw new AssertionError("FALLO #" + aserciones + ": Se esperaba IllegalArgumentException -> " + msg);
    }

    public static void main(String[] args) throws Exception {
        probarValidacionesYReglas();
        probarStateIteratorYMediator();
        probarGeneracionReportes();
        probarConsolaYSW();
        System.out.println("TODAS LAS PRUEBAS PASARON (" + aserciones + " aserciones verificadas).");
    }

    private static void probarValidacionesYReglas() {
        Estudiante ok = new Estudiante("L00412021", "Rosero", "Bryan", "bryan.rosero@espe.edu.ec", 14.0, 14.0, 14.0);
        verificarCerca(14.00, ok.getPromedio(), "Promedio 14.00 exacto");
        verificar("APROBADO".equals(ok.getResultado()), "14.00 es APROBADO");
        verificar(ok.getEstado() instanceof EstadoAprobado, "Estado inicial EstadoAprobado");

        Estudiante limite = new Estudiante("L00007077", "Ruiz", "Jenny", "jenny@espe.edu.ec", 14.0, 14.0, 13.97);
        verificarCerca(13.99, limite.getPromedio(), "Promedio 13.99 con 2 decimales");
        verificar("NO APROBADO".equals(limite.getResultado()), "13.99 es NO APROBADO");
        verificar(limite.getEstado() instanceof EstadoNoAprobado, "Estado inicial EstadoNoAprobado");

        verificarError(() -> new Estudiante("L00-1234", "A", "B", "a@b.com", 10, 10, 10), "ID con guion");
        verificarError(() -> new Estudiante("A00412021", "A", "B", "a@b.com", 10, 10, 10), "ID sin L00");
        verificarError(() -> new Estudiante("L00412021", "", "B", "a@b.com", 10, 10, 10), "Apellidos vacios");
        verificarError(() -> new Estudiante("L00412021", "A", "  ", "a@b.com", 10, 10, 10), "Nombres vacios");
        verificarError(() -> new Estudiante("L00412021", "A", "B", "sin-arroba", 10, 10, 10), "Email invalido");
        verificarError(() -> new Estudiante("L00412021", "A", "B", "a@b.com", -0.1, 10, 10), "Nota < 0");
        verificarError(() -> new Estudiante("L00412021", "A", "B", "a@b.com", 10, 20.01, 10), "Nota > 20");
    }

    private static void probarStateIteratorYMediator() throws Exception {
        Path temp = Files.createTempFile("crud3_", ".txt");
        Files.deleteIfExists(temp);
        try {
            CentralAcademicaMediator mediador = new CentralAcademicaMediator(temp.toString());
            mediador.registrarEstudiante("L00412021", "Rosero", "Bryan", "bryan@espe.edu.ec", 16.0, 17.0, 18.0);
            mediador.registrarEstudiante("L00007077", "Ruiz", "Jenny", "jenny@espe.edu.ec", 11.0, 12.0, 13.0);
            mediador.registrarEstudiante("L00123456", "Perez", "Juan", "juan@espe.edu.ec", 15.0, 15.0, 15.0);

            // Unicidad de ID
            verificarError(() -> mediador.registrarEstudiante("L00412021", "Otro", "X", "x@y.com", 15, 15, 15), "ID duplicado");

            // State: transicion NO APROBADO -> APROBADO via Mediator
            mediador.modificarEstudiante("L00007077", "Ruiz", "Jenny", "jenny@espe.edu.ec", 15.0, 16.0, 17.0);
            Estudiante actualizado = mediador.buscarPorId("L00007077");
            verificar("APROBADO".equals(actualizado.getResultado()), "Transicion State tras mejorar notas");
            verificar(actualizado.getEstado() instanceof EstadoAprobado, "Instancia EstadoAprobado tras transicion");

            // Mediator: bitacora registra evento CAMBIO_ESTADO_RESULTADO
            boolean hayCambioEstado = mediador.obtenerBitacora().stream()
                .anyMatch(l -> l.contains("CAMBIO_ESTADO_RESULTADO") && l.contains("L00007077"));
            verificar(hayCambioEstado, "Mediator registra transicion de estado en bitacora");

            // Iterator: ranking descendente (L00412021=17.00, L00007077=16.00, L00123456=15.00)
            IteradorEstudiantes itRank = mediador.crearIterador("RANKING");
            List<String> orden = new ArrayList<>();
            while (itRank.tieneSiguiente()) {
                orden.add(itRank.siguiente().getId());
            }
            verificar(orden.equals(List.of("L00412021", "L00007077", "L00123456")), "Iterator Ranking orden descendente");

            IteradorEstudiantes itAprob = mediador.crearIterador("APROBADO");
            int aprobados = 0;
            while (itAprob.tieneSiguiente()) {
                itAprob.siguiente();
                aprobados++;
            }
            verificar(aprobados == 3, "Iterator APROBADO cuenta 3 aprobados");
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static void probarConsolaYSW() throws Exception {
        Path temp = Files.createTempFile("crud3_ui_", ".txt");
        Files.deleteIfExists(temp);
        try {
            CentralAcademicaMediator mediador = new CentralAcademicaMediator(temp.toString());
            String entrada = "1\nL00412021\nRosero\nBryan\nbryan@espe.edu.ec\n14\n15\n16\n2\n5\n5\n0\n";
            var origIn = System.in;
            var origOut = System.out;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try {
                System.setIn(new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8)));
                System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
                new ConsolaView(mediador).ejecutar();
            } finally {
                System.setIn(origIn);
                System.setOut(origOut);
            }
            String salida = out.toString(StandardCharsets.UTF_8);
            verificar(salida.contains("15.00") && salida.contains("APROBADO"), "Consola muestra promedio y resultado");

            PanelEstudiantes panel = new PanelEstudiantes(mediador);
            verificar(panel.getComponentCount() > 0, "PanelEstudiantes Swing construido correctamente");
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static void probarGeneracionReportes() throws Exception {
        Path tempDatos = Files.createTempFile("crud_rep_dat_", ".txt");
        Path tempOut = Files.createTempFile("crud_rep_out_", ".txt");
        Files.deleteIfExists(tempDatos);
        Files.deleteIfExists(tempOut);
        try {
            CentralAcademicaMediator mediador = new CentralAcademicaMediator(tempDatos.toString());
            mediador.registrarEstudiante("L00412021", "Rosero", "Bryan", "bryan@espe.edu.ec", 16.0, 17.0, 18.0);
            mediador.registrarEstudiante("L00123456", "Perez", "Juan", "juan@espe.edu.ec", 11.0, 12.0, 13.0);

            GeneradorReporteFacade facade = new GeneradorReporteFacade(mediador, tempOut);
            String reporte = facade.generarReporte("RANKING", true, true);
            verificar(reporte.contains("REPORTE ACADEMICO DE ESTUDIANTES"), "Encabezado Decorator presente");
            verificar(reporte.contains("L00412021") && reporte.contains("L00123456"), "Registros Iterator presentes");
            verificar(reporte.contains("RESUMEN: Total=2 | Aprobados=1 | No Aprobados=1"), "Resumen Decorator exacto");

            Path exportado = facade.exportarReporteTXT("APROBADO", true, true);
            String leido = Files.readString(exportado, StandardCharsets.UTF_8);
            verificar(leido.contains("L00412021") && !leido.contains("L00123456"), "Exportacion filtrada APROBADO correcta");
        } finally {
            Files.deleteIfExists(tempDatos);
            Files.deleteIfExists(tempOut);
        }
    }
}

