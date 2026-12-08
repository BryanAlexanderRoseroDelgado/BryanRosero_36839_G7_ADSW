import controlador.EstudianteController;
import controlador.GestionAcademicaFacade;
import modelo.Estudiante;
import modelo.EstudianteRepositorio;
import modelo.composite.ActividadEvaluada;
import modelo.composite.EvaluacionCompuesta;
import modelo.decorator.BonoAsistenciaDecorator;
import modelo.decorator.BonoProyectoIntegradorDecorator;
import modelo.decorator.CalculoNota;
import modelo.decorator.CalculoNotaBase;
import modelo.decorator.MencionHonorDecorator;
import modelo.decorator.PenalizacionAtrasoDecorator;
import modelo.iterator.IteradorEstudiantes;
import vista.ConsolaView;
import vista.PanelAcademico;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Suite de pruebas unitarias y de integracion para validar:
 * 1. Reglas obligatorias de Estudiante (ID L00XXXXXX, apellidos, nombres, email, P1/P2/P3, promedio, resultado).
 * 2. Los 6 patrones de diseno (Composite, Decorator, Facade, Iterator, Mediator, State).
 * 3. Persistencia, compatibilidad legada C++ y flujo interactivo en ConsolaView.
 */
public class PruebasIntegracionPatrones {
    private static int pruebasEjecutadas = 0;

    private static void verificar(boolean condicion, String mensaje) {
        pruebasEjecutadas++;
        if (!condicion) {
            throw new AssertionError("FALLO EN PRUEBA #" + pruebasEjecutadas + ": " + mensaje);
        }
    }

    private static void verificarCerca(double esperado, double actual, String mensaje) {
        verificar(Math.abs(esperado - actual) < 0.001,
            mensaje + " (esperado=" + esperado + ", actual=" + actual + ")");
    }

    private static void verificarExcepcion(Runnable accion, Class<? extends Throwable> tipoEsperado, String mensaje) {
        pruebasEjecutadas++;
        try {
            accion.run();
        } catch (Throwable t) {
            if (tipoEsperado.isInstance(t)) {
                return;
            }
            throw new AssertionError("FALLO EN PRUEBA #" + pruebasEjecutadas + ": " + mensaje
                + " (excepcion esperada=" + tipoEsperado.getSimpleName() + ", obtenida=" + t.getClass().getSimpleName() + ")");
        }
        throw new AssertionError("FALLO EN PRUEBA #" + pruebasEjecutadas + ": Se esperaba excepcion "
            + tipoEsperado.getSimpleName() + " -> " + mensaje);
    }

    public static void main(String[] args) throws Exception {
        probarValidacionesReglasNegocio();
        probarPatronComposite();
        probarPatronDecorator();
        probarPatronState();
        probarPatronIterator();
        probarPatronMediatorYFacade();
        probarPersistenciaYCompatibilidadLegada();
        probarFlujoConsolaInteractivo();
        probarPanelGraficoSwing();

        System.out.println("TODAS LAS PRUEBAS PASARON EXITOSAMENTE (" + pruebasEjecutadas + " aserciones verificadas).");
    }

    private static void probarValidacionesReglasNegocio() {
        Estudiante est = new Estudiante("L00412021", "Rosero", "Bryan", "bryan.rosero@espe.edu.ec", 15.0, 14.0, 13.0);
        verificarCerca(14.00, est.getPromedio(), "Promedio exacto de (15+14+13)/3");
        verificar("APROBADO".equals(est.getResultado()), "Promedio 14.00 debe ser APROBADO");

        Estudiante limiteNoAprobado = new Estudiante("L00007077", "Ruiz", "Jenny", "jenny@espe.edu.ec", 14.0, 14.0, 13.97);
        verificarCerca(13.99, limiteNoAprobado.getPromedio(), "Redondeo a 2 decimales (13.99)");
        verificar("NO APROBADO".equals(limiteNoAprobado.getResultado()), "Promedio 13.99 debe ser NO APROBADO");

        verificarExcepcion(() -> new Estudiante("L00-1234", "A", "B", "a@b.com", 10, 10, 10),
            IllegalArgumentException.class, "ID invalido con guion");
        verificarExcepcion(() -> new Estudiante("A00412021", "A", "B", "a@b.com", 10, 10, 10),
            IllegalArgumentException.class, "ID debe empezar con L00");
        verificarExcepcion(() -> new Estudiante("L00412021", "  ", "B", "a@b.com", 10, 10, 10),
            IllegalArgumentException.class, "Apellidos obligatorios");
        verificarExcepcion(() -> new Estudiante("L00412021", "A", "", "a@b.com", 10, 10, 10),
            IllegalArgumentException.class, "Nombres obligatorios");
        verificarExcepcion(() -> new Estudiante("L00412021", "A", "B", "correo-invalido", 10, 10, 10),
            IllegalArgumentException.class, "Email formato valido");
        verificarExcepcion(() -> new Estudiante("L00412021", "A", "B", "a@b.com", 20.1, 10, 10),
            IllegalArgumentException.class, "Nota P1 > 20 rechazada");
        verificarExcepcion(() -> new Estudiante("L00412021", "A", "B", "a@b.com", 10, -0.5, 10),
            IllegalArgumentException.class, "Nota P2 < 0 rechazada");
    }

    private static void probarPatronComposite() {
        EvaluacionCompuesta parcial1 = new EvaluacionCompuesta("Primer Parcial", 1.0);
        parcial1.agregar(new ActividadEvaluada("Taller 1", 16.0, 0.30));
        parcial1.agregar(new ActividadEvaluada("Prueba", 14.0, 0.30));
        parcial1.agregar(new ActividadEvaluada("Examen", 18.0, 0.40));
        // (16*0.3 + 14*0.3 + 18*0.4) = 4.8 + 4.2 + 7.2 = 16.20
        verificarCerca(16.20, parcial1.calcularNota(), "Calculo ponderado Composite del Parcial 1");

        Estudiante est = new Estudiante("L00412021", "Rosero", "Bryan", "bryan@espe.edu.ec", 10.0, 15.0, 15.0);
        est.registrarEvaluacionParcial(1, parcial1);
        verificarCerca(16.20, est.getNotaParcial(1), "Parcial 1 actualizado via Composite");
        verificarCerca(15.40, est.getPromedio(), "Promedio de (16.20 + 15.0 + 15.0) / 3 = 15.40");

        String arbol = est.getConsolidadoSemestral().generarDetalle(0);
        verificar(arbol.contains("Consolidado Semestral") && arbol.contains("Taller 1") && arbol.contains("Examen"),
            "Detalle recursivo Composite contiene nodos padre e hijos");
    }

    private static void probarPatronDecorator() {
        Estudiante est = new Estudiante("L00412021", "Rosero", "Bryan", "bryan@espe.edu.ec", 17.50, 17.50, 17.50);
        est.setAsistenciaDestacada(true);
        est.setProyectoIntegrador(true);
        est.setPenalizacionAcumulada(0.25);

        CalculoNota cadena = new MencionHonorDecorator(
            new PenalizacionAtrasoDecorator(
                new BonoProyectoIntegradorDecorator(
                    new BonoAsistenciaDecorator(new CalculoNotaBase())
                )
            )
        );

        // 17.50 + 0.50 + 1.00 - 0.25 = 18.75
        verificarCerca(18.75, cadena.calcularNotaFinal(est), "Calculo encadenado Decorator");
        verificarCerca(17.50, est.getPromedio(), "Decorator no modifica el promedio base del estudiante");
        String desc = cadena.describirCalculo(est);
        verificar(desc.contains("Bono Asistencia") && desc.contains("MENCION DE HONOR"),
            "Descripcion Decorator incluye bono y mencion de honor");

        // Tope maximo en 20.00
        Estudiante tope = new Estudiante("L00999999", "Top", "Student", "top@espe.edu.ec", 19.80, 19.80, 19.80);
        tope.setAsistenciaDestacada(true);
        tope.setProyectoIntegrador(true);
        verificarCerca(20.00, cadena.calcularNotaFinal(tope), "Decorator acota nota maxima a 20.00");
    }

    private static void probarPatronState() {
        Estudiante enConstruccion = new Estudiante("L00111222", "Prueba", "State", "state@espe.edu.ec");
        verificar("SIN_CALIFICAR".equals(enConstruccion.getNombreEstado()), "Estado inicial SIN_CALIFICAR");
        verificarExcepcion(() -> enConstruccion.aplicarRecuperacion(15.0), IllegalStateException.class,
            "No permite supletorio en SIN_CALIFICAR");

        enConstruccion.registrarNotaParcialDirecta(1, 12.0);
        verificar("EN_CURSO".equals(enConstruccion.getNombreEstado()), "Con 1 parcial pasa a EN_CURSO");
        enConstruccion.registrarNotaParcialDirecta(2, 12.0);
        verificar("EN_CURSO".equals(enConstruccion.getNombreEstado()), "Con 2 parciales sigue EN_CURSO");
        verificar(enConstruccion.obtenerDiagnosticoEstado().contains("18.00"),
            "Diagnostico EN_CURSO calcula nota necesaria en 3er parcial (42-24=18)");

        enConstruccion.registrarNotaParcialDirecta(3, 12.0);
        verificar("SUPLETORIO".equals(enConstruccion.getNombreEstado()), "Promedio 12.00 pasa a SUPLETORIO");
        verificar(!enConstruccion.puedeGenerarCertificado(), "No emite certificado en SUPLETORIO");

        enConstruccion.aplicarRecuperacion(15.5);
        verificar("APROBADO".equals(enConstruccion.getNombreEstado()), "Supletorio >= 14.0 transiciona a APROBADO");
        verificar(enConstruccion.puedeGenerarCertificado(), "APROBADO habilita certificado");
        verificarExcepcion(() -> enConstruccion.aplicarRecuperacion(16.0), IllegalStateException.class,
            "No permite segundo supletorio en estado APROBADO");

        Estudiante reprobado = new Estudiante("L00333444", "Bajo", "Promedio", "bajo@espe.edu.ec", 7.0, 8.0, 8.5);
        verificar("REPROBADO".equals(reprobado.getNombreEstado()), "Promedio < 9.00 pasa directo a REPROBADO");
        verificarExcepcion(() -> reprobado.aplicarRecuperacion(18.0), IllegalStateException.class,
            "REPROBADO directo no habilita supletorio");
    }

    private static void probarPatronIterator() throws Exception {
        Path tempFile = Files.createTempFile("crud_iter_", ".txt");
        Files.deleteIfExists(tempFile);
        try {
            GestionAcademicaFacade facade = new GestionAcademicaFacade(tempFile.toString());
            facade.registrarEstudiante("L00000001", "Arias", "Ana", "ana@espe.edu.ec", 12.0, 12.0, 12.0);
            facade.registrarEstudiante("L00000002", "Benitez", "Luis", "luis@espe.edu.ec", 18.0, 19.0, 17.0);
            facade.registrarEstudiante("L00000003", "Castro", "Sofi", "sofi@espe.edu.ec", 7.0, 8.0, 7.5);
            facade.registrarEstudiante("L00000004", "Diaz", "Marco", "marco@espe.edu.ec", 14.0, 15.0, 16.0);

            IteradorEstudiantes itAprobados = facade.crearIteradorPorResultado("APROBADO");
            List<String> idsAprobados = new ArrayList<>();
            while (itAprobados.tieneSiguiente()) {
                idsAprobados.add(itAprobados.siguiente().getId());
            }
            verificar(idsAprobados.size() == 2 && idsAprobados.contains("L00000002") && idsAprobados.contains("L00000004"),
                "Iterador por resultado APROBADO");

            IteradorEstudiantes itRanking = facade.crearIteradorRanking();
            List<String> ordenRanking = new ArrayList<>();
            while (itRanking.tieneSiguiente()) {
                ordenRanking.add(itRanking.siguiente().getId());
            }
            verificar(ordenRanking.equals(List.of("L00000002", "L00000004", "L00000001", "L00000003")),
                "Iterador ranking descendente por promedio");
            itRanking.reiniciar();
            verificar("L00000002".equals(itRanking.siguiente().getId()), "Reinicio de iterador funciona");
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    private static void probarPatronMediatorYFacade() throws Exception {
        Path tempFile = Files.createTempFile("crud_med_", ".txt");
        Files.deleteIfExists(tempFile);
        try {
            GestionAcademicaFacade facade = new GestionAcademicaFacade(tempFile.toString());
            facade.registrarEstudiante("L00412021", "Rosero", "Bryan", "bryan@espe.edu.ec", 11.0, 12.0, 11.5);
            verificar(!facade.obtenerAlertasAcademicas().isEmpty(),
                "Mediator dispara ServicioAlertas para promedio < 14.0");
            verificar(facade.obtenerBitacoraAuditoria().size() >= 2,
                "Mediator registra eventos en BitacoraAuditoria");

            facade.actualizarNotaParcial("L00412021", 3, 19.0);
            Estudiante actualizado = facade.consultarPorId("L00412021");
            verificar("APROBADO".equals(actualizado.getNombreEstado()),
                "Mediator coordina MotorEstado ante cambio de parcial");
            String cert = facade.emitirCertificadoAcademico("L00412021");
            verificar(cert.contains("CERTIFICADO DE APROBACION ACADEMICA") && cert.contains("L00412021"),
                "Facade emite certificado valido tras aprobar");
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    private static void probarPersistenciaYCompatibilidadLegada() throws Exception {
        Path tempFile = Files.createTempFile("crud_repo_", ".txt");
        try {
            Files.writeString(tempFile, "L00-1234 \"Juan Carlos\" \"Perez\" \"Av. Amazonas\"\n", StandardCharsets.UTF_8);
            EstudianteRepositorio repo = new EstudianteRepositorio(tempFile.toString());
            Estudiante legado = repo.obtenerPorId("L00001234");
            verificar("L00001234".equals(legado.getId()), "Migracion de ID legado L00-1234 -> L00001234");
            verificar(Estudiante.esEmailValido(legado.getEmail()), "Email generado en migracion legada es valido");

            // Guardar con rubros Composite y recargar
            legado.registrarNotaParcialDirecta(2, 16.0);
            legado.registrarNotaParcialDirecta(3, 17.0);
            legado.agregarRubroAParcial(1, "Taller 1", 18.0, 0.5);
            legado.agregarRubroAParcial(1, "Examen 1", 14.0, 0.5);
            legado.setAsistenciaDestacada(true);
            repo.actualizar(legado);

            Estudiante recargado = repo.obtenerPorId("L00001234");
            verificarCerca(16.00, recargado.getNotaParcial(1), "Rubros Composite de P1 persistidos y recargados");
            verificar(recargado.getParcial(1).getComponentes().size() == 2, "Dos rubros restaurados en Parcial 1");
            verificar(recargado.isAsistenciaDestacada(), "Bandera Decorator persistida");
            verificar("APROBADO".equals(recargado.getNombreEstado()), "Estado restaurado correctamente");
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    private static void probarFlujoConsolaInteractivo() throws Exception {
        Path tempFile = Files.createTempFile("crud_cli_", ".txt");
        Files.deleteIfExists(tempFile);
        try {
            String entrada = String.join("\n",
                "1", "L00555666", "Vega", "Carlos", "carlos.vega@espe.edu.ec", "15", "16", "17",
                "2", "5",
                "8", "L00555666",
                "9",
                "0"
            ) + "\n";

            ByteArrayInputStream in = new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8));
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            var origIn = System.in;
            var origOut = System.out;
            try {
                System.setIn(in);
                System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
                EstudianteController controller = new EstudianteController(new GestionAcademicaFacade(tempFile.toString()));
                new ConsolaView(controller).ejecutar();
            } finally {
                System.setIn(origIn);
                System.setOut(origOut);
            }

            String salida = out.toString(StandardCharsets.UTF_8);
            verificar(salida.contains("Estudiante registrado correctamente"), "CLI registra estudiante");
            verificar(salida.contains("16.00") && salida.contains("APROBADO"), "CLI calcula promedio y resultado");
            verificar(salida.contains("CERTIFICADO DE APROBACION ACADEMICA"), "CLI emite certificado");
            verificar(salida.contains("Bitacora de Auditoria"), "CLI muestra bitacora Mediator");
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    private static void probarPanelGraficoSwing() throws Exception {
        Path tempFile = Files.createTempFile("crud_gui_", ".txt");
        Files.deleteIfExists(tempFile);
        try {
            EstudianteController controller = new EstudianteController(new GestionAcademicaFacade(tempFile.toString()));
            controller.registrar("L00412021", "Rosero", "Bryan", "bryan@espe.edu.ec", 16.0, 17.0, 18.0);
            PanelAcademico panel = new PanelAcademico(controller);
            verificar(panel.getComponentCount() > 0, "PanelAcademico construye todos sus subpaneles visuales");
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }
}

