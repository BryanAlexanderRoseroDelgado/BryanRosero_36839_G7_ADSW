package controlador;

import modelo.Estudiante;
import modelo.iterator.IteradorEstudiantes;
import java.util.List;

/**
 * Controlador MVC migrado desde EstudianteController.cpp.
 *
 * Delega las operaciones complejas a GestionAcademicaFacade (patron Facade)
 * manteniendo la separacion de capas Vista - Controlador - Modelo.
 */
public class EstudianteController {
    private final GestionAcademicaFacade facade;

    public EstudianteController() {
        this(new GestionAcademicaFacade());
    }

    public EstudianteController(GestionAcademicaFacade facade) {
        if (facade == null) {
            throw new IllegalArgumentException("La fachada academica no puede ser nula.");
        }
        this.facade = facade;
    }

    public Estudiante registrar(String id, String apellidos, String nombres, String email,
                                double notaP1, double notaP2, double notaP3) {
        return facade.registrarEstudiante(id, apellidos, nombres, email, notaP1, notaP2, notaP3);
    }

    public Estudiante consultarPorId(String id) {
        return facade.consultarPorId(id);
    }

    public Estudiante modificarDatos(String id, String apellidos, String nombres, String email) {
        return facade.modificarDatosPersonales(id, apellidos, nombres, email);
    }

    public void eliminar(String id) {
        facade.eliminarEstudiante(id);
    }

    public Estudiante actualizarTresParciales(String id, double p1, double p2, double p3) {
        return facade.actualizarNotasTresParciales(id, p1, p2, p3);
    }

    public Estudiante actualizarUnParcial(String id, int numParcial, double nota) {
        return facade.actualizarNotaParcial(id, numParcial, nota);
    }

    public Estudiante agregarRubroParcial(String id, int numParcial, String rubro, double nota, double peso) {
        return facade.agregarRubroAParcial(id, numParcial, rubro, nota, peso);
    }

    public String obtenerDetalleComposite(String id) {
        return facade.obtenerDetalleEvaluacionesComposite(id);
    }

    public Estudiante configurarReglasDecorator(String id, boolean asistencia, boolean proyecto, double penalizacion) {
        return facade.configurarReglasDecorator(id, asistencia, proyecto, penalizacion);
    }

    public String describirCalculoDecorado(String id, boolean conAsistencia, boolean conProyecto,
                                           boolean conPenalizacion, boolean conHonor) {
        return facade.describirCalculoDecorado(id, conAsistencia, conProyecto, conPenalizacion, conHonor);
    }

    public double calcularNotaFinalDecorada(String id, boolean conAsistencia, boolean conProyecto,
                                            boolean conPenalizacion, boolean conHonor) {
        return facade.calcularNotaFinalDecorada(id, conAsistencia, conProyecto, conPenalizacion, conHonor);
    }

    public Estudiante aplicarSupletorio(String id, double notaSupletorio) {
        return facade.aplicarRecuperacion(id, notaSupletorio);
    }

    public String emitirCertificado(String id) {
        return facade.emitirCertificadoAcademico(id);
    }

    public IteradorEstudiantes iterarTodos() {
        return facade.crearIteradorTodos();
    }

    public IteradorEstudiantes iterarPorEstado(String estado) {
        return facade.crearIteradorPorEstado(estado);
    }

    public IteradorEstudiantes iterarPorResultado(String resultado) {
        return facade.crearIteradorPorResultado(resultado);
    }

    public IteradorEstudiantes iterarRanking() {
        return facade.crearIteradorRanking();
    }

    public List<String> obtenerAlertas() {
        return facade.obtenerAlertasAcademicas();
    }

    public List<String> obtenerAuditoria() {
        return facade.obtenerBitacoraAuditoria();
    }
}

