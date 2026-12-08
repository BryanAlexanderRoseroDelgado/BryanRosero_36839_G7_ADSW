package controlador;

import modelo.Estudiante;
import modelo.EstudianteRepositorio;
import modelo.decorator.BonoAsistenciaDecorator;
import modelo.decorator.BonoProyectoIntegradorDecorator;
import modelo.decorator.CalculoNota;
import modelo.decorator.CalculoNotaBase;
import modelo.decorator.MencionHonorDecorator;
import modelo.decorator.PenalizacionAtrasoDecorator;
import modelo.iterator.CatalogoEstudiantes;
import modelo.iterator.IteradorEstudiantes;
import modelo.mediator.BitacoraAuditoriaColleague;
import modelo.mediator.CentralAcademicaMediator;
import modelo.mediator.GestorCalificacionesColleague;
import modelo.mediator.GestorPersistenciaColleague;
import modelo.mediator.MotorEstadoColleague;
import modelo.mediator.ServicioAlertasColleague;

import java.util.List;
import java.util.Locale;

/**
 * [PATRON FACADE - Participante: Facade (Fachada)]
 *
 * Provee una interfaz unificada y de alto nivel para la gestion academica de
 * estudiantes y sus calificaciones de Primer, Segundo y Tercer Parcial.
 *
 * Justificacion: Oculta a la vista (ConsolaView) y a posibles clientes externos
 * (GUI o API) la complejidad de orquestar seis subsistemas colaboradores:
 * Repositorio, Composite (estructura de parciales y rubros), Decorator (reglas
 * dinamicas de bonos/penalizaciones), State (ciclo academico y supletorio),
 * Iterator (consultas y rankings) y Mediator (alertas y auditoria).
 */
public class GestionAcademicaFacade {
    private final EstudianteRepositorio repositorio;
    private final GestorPersistenciaColleague persistencia;
    private final GestorCalificacionesColleague calificaciones;
    private final MotorEstadoColleague motorEstado;
    private final ServicioAlertasColleague servicioAlertas;
    private final BitacoraAuditoriaColleague bitacora;

    public GestionAcademicaFacade() {
        this("datos/estudiantes.txt");
    }

    public GestionAcademicaFacade(String rutaArchivo) {
        this.repositorio = new EstudianteRepositorio(rutaArchivo);
        this.persistencia = new GestorPersistenciaColleague(repositorio);
        this.calificaciones = new GestorCalificacionesColleague();
        this.motorEstado = new MotorEstadoColleague();
        this.servicioAlertas = new ServicioAlertasColleague();
        this.bitacora = new BitacoraAuditoriaColleague();
        // Conecta todos los colegas mediante el ConcreteMediator
        new CentralAcademicaMediator(persistencia, calificaciones, motorEstado, servicioAlertas, bitacora);
    }

    // --- Operaciones CRUD con validacion obligatoria ---

    public Estudiante registrarEstudiante(String id, String apellidos, String nombres, String email,
                                        double notaP1, double notaP2, double notaP3) {
        Estudiante nuevo = new Estudiante(id, apellidos, nombres, email, notaP1, notaP2, notaP3);
        persistencia.guardarNuevo(nuevo);
        return nuevo;
    }

    public Estudiante consultarPorId(String id) {
        return repositorio.obtenerPorId(id);
    }

    public Estudiante modificarDatosPersonales(String id, String apellidos, String nombres, String email) {
        Estudiante est = repositorio.obtenerPorId(id);
        est.setApellidos(apellidos);
        est.setNombres(nombres);
        est.setEmail(email);
        persistencia.persistirActualizacion(est, true);
        return est;
    }

    public void eliminarEstudiante(String id) {
        persistencia.eliminar(id);
    }

    // --- Gestion de notas del Primer, Segundo y Tercer Parcial (COMPOSITE + MEDIATOR + STATE) ---

    public Estudiante actualizarNotasTresParciales(String id, double notaP1, double notaP2, double notaP3) {
        Estudiante est = repositorio.obtenerPorId(id);
        est.registrarNotaParcialDirecta(1, notaP1);
        est.registrarNotaParcialDirecta(2, notaP2);
        est.registrarNotaParcialDirecta(3, notaP3);
        calificaciones.notificarCalificacionActualizada(
            est,
            String.format(Locale.US, "Notas actualizadas P1=%.2f, P2=%.2f, P3=%.2f -> Prom=%.2f (%s)",
                est.getNotaParcial(1), est.getNotaParcial(2), est.getNotaParcial(3),
                est.getPromedio(), est.getResultado())
        );
        return est;
    }

    public Estudiante actualizarNotaParcial(String id, int numeroParcial, double nota) {
        Estudiante est = repositorio.obtenerPorId(id);
        est.registrarNotaParcialDirecta(numeroParcial, nota);
        calificaciones.notificarCalificacionActualizada(
            est,
            String.format(Locale.US, "Parcial %d actualizado a %.2f -> Prom=%.2f (%s)",
                numeroParcial, est.getNotaParcial(numeroParcial), est.getPromedio(), est.getResultado())
        );
        return est;
    }

    public Estudiante agregarRubroAParcial(String id, int numeroParcial, String nombreRubro, double nota, double peso) {
        Estudiante est = repositorio.obtenerPorId(id);
        est.agregarRubroAParcial(numeroParcial, nombreRubro, nota, peso);
        calificaciones.notificarCalificacionActualizada(
            est,
            String.format(Locale.US, "Rubro '%s' (%.2f, peso %.2f) agregado a Parcial %d -> Parcial=%.2f, Prom=%.2f",
                nombreRubro, nota, peso, numeroParcial, est.getNotaParcial(numeroParcial), est.getPromedio())
        );
        return est;
    }

    public String obtenerDetalleEvaluacionesComposite(String id) {
        Estudiante est = repositorio.obtenerPorId(id);
        return est.getConsolidadoSemestral().generarDetalle(0);
    }

    // --- Operaciones del patron DECORATOR ---

    public Estudiante configurarReglasDecorator(String id, boolean asistenciaDestacada,
                                                boolean proyectoIntegrador, double penalizacion) {
        Estudiante est = repositorio.obtenerPorId(id);
        est.setAsistenciaDestacada(asistenciaDestacada);
        est.setProyectoIntegrador(proyectoIntegrador);
        est.setPenalizacionAcumulada(penalizacion);
        persistencia.persistirActualizacion(est, true);
        return est;
    }

    public CalculoNota construirCalculoNota(boolean conAsistencia, boolean conProyecto,
                                            boolean conPenalizacion, boolean conHonor) {
        CalculoNota calculo = new CalculoNotaBase();
        if (conAsistencia) {
            calculo = new BonoAsistenciaDecorator(calculo);
        }
        if (conProyecto) {
            calculo = new BonoProyectoIntegradorDecorator(calculo);
        }
        if (conPenalizacion) {
            calculo = new PenalizacionAtrasoDecorator(calculo);
        }
        if (conHonor) {
            calculo = new MencionHonorDecorator(calculo);
        }
        return calculo;
    }

    public double calcularNotaFinalDecorada(String id, boolean conAsistencia, boolean conProyecto,
                                            boolean conPenalizacion, boolean conHonor) {
        Estudiante est = repositorio.obtenerPorId(id);
        return construirCalculoNota(conAsistencia, conProyecto, conPenalizacion, conHonor).calcularNotaFinal(est);
    }

    public String describirCalculoDecorado(String id, boolean conAsistencia, boolean conProyecto,
                                           boolean conPenalizacion, boolean conHonor) {
        Estudiante est = repositorio.obtenerPorId(id);
        return construirCalculoNota(conAsistencia, conProyecto, conPenalizacion, conHonor).describirCalculo(est);
    }

    // --- Operaciones del patron STATE ---

    public Estudiante aplicarRecuperacion(String id, double notaSupletorio) {
        Estudiante est = repositorio.obtenerPorId(id);
        String estadoPrevio = est.getNombreEstado();
        est.aplicarRecuperacion(notaSupletorio);
        calificaciones.notificarRecuperacionAplicada(
            est,
            String.format(Locale.US, "Supletorio=%.2f | Estado %s -> %s",
                notaSupletorio, estadoPrevio, est.getNombreEstado())
        );
        return est;
    }

    public String emitirCertificadoAcademico(String id) {
        Estudiante est = repositorio.obtenerPorId(id);
        if (!est.puedeGenerarCertificado()) {
            throw new IllegalStateException(
                "No se puede emitir certificado de aprobacion en estado " + est.getNombreEstado()
                    + ". Diagnostico: " + est.obtenerDiagnosticoEstado()
            );
        }
        CalculoNota calculo = construirCalculoNota(true, true, true, true);
        double notaFinal = calculo.calcularNotaFinal(est);
        return String.format(
            Locale.US,
            "=== CERTIFICADO DE APROBACION ACADEMICA ===%n"
                + "ID: %s | Estudiante: %s %s | Email: %s%n"
                + "P1: %.2f | P2: %.2f | P3: %.2f | Promedio Base: %.2f (%s)%n"
                + "Evaluacion Final Decorada: %.2f/20%n"
                + "Detalle: %s%n"
                + "Estado del Ciclo: %s",
            est.getId(), est.getApellidos(), est.getNombres(), est.getEmail(),
            est.getNotaParcial(1), est.getNotaParcial(2), est.getNotaParcial(3),
            est.getPromedio(), est.getResultado(),
            notaFinal, calculo.describirCalculo(est), est.getNombreEstado()
        );
    }

    // --- Operaciones del patron ITERATOR ---

    private CatalogoEstudiantes obtenerCatalogo() {
        return new CatalogoEstudiantes(repositorio.obtenerTodos());
    }

    public IteradorEstudiantes crearIteradorTodos() {
        return obtenerCatalogo().crearIteradorTodos();
    }

    public IteradorEstudiantes crearIteradorPorEstado(String estado) {
        return obtenerCatalogo().crearIteradorPorEstado(estado);
    }

    public IteradorEstudiantes crearIteradorPorResultado(String resultado) {
        return obtenerCatalogo().crearIteradorPorResultado(resultado);
    }

    public IteradorEstudiantes crearIteradorRanking() {
        return obtenerCatalogo().crearIteradorRanking();
    }

    // --- Consultas de salida del patron MEDIATOR ---

    public List<String> obtenerAlertasAcademicas() {
        return servicioAlertas.getAlertas();
    }

    public List<String> obtenerBitacoraAuditoria() {
        return bitacora.getRegistros();
    }
}

