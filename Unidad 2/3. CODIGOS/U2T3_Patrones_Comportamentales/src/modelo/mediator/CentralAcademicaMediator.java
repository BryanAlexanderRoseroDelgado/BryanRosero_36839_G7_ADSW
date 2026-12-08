package modelo.mediator;

import modelo.Estudiante;
import modelo.EstudianteRepositorio;
import modelo.iterator.IteradorEstudiantes;

import java.util.List;

/**
 * [PATRON MEDIATOR - Participante: ConcreteMediator (Mediador Concreto)]
 *
 * Centraliza la comunicacion entre GestorDatosColleague, EvaluadorEstadoColleague,
 * CatalogoColleague y BitacoraColleague evitando dependencias directas entre ellos.
 */
public class CentralAcademicaMediator implements MediadorAcademico {
    private final GestorDatosColleague gestorDatos;
    private final EvaluadorEstadoColleague evaluadorEstado;
    private final CatalogoColleague catalogo;
    private final BitacoraColleague bitacora;

    public CentralAcademicaMediator() {
        this("datos/estudiantes.txt");
    }

    public CentralAcademicaMediator(String rutaArchivo) {
        this.gestorDatos = new GestorDatosColleague(new EstudianteRepositorio(rutaArchivo));
        this.evaluadorEstado = new EvaluadorEstadoColleague();
        this.catalogo = new CatalogoColleague();
        this.bitacora = new BitacoraColleague();

        this.gestorDatos.setMediador(this);
        this.evaluadorEstado.setMediador(this);
        this.catalogo.setMediador(this);
        this.bitacora.setMediador(this);
    }

    @Override
    public void notificar(ColegaSistema remitente, EventoSistema evento, Estudiante estudiante, String detalle) {
        bitacora.registrar(remitente, evento, estudiante, detalle);

        switch (evento) {
            case ESTUDIANTE_REGISTRADO, ESTUDIANTE_MODIFICADO -> evaluadorEstado.sincronizarEstado(estudiante);
            case ESTUDIANTE_ELIMINADO, CAMBIO_ESTADO_RESULTADO -> { }
        }
    }

    // --- Operaciones expuestas a la vista a traves del mediador ---

    public Estudiante registrarEstudiante(String id, String apellidos, String nombres, String email,
                                        double p1, double p2, double p3) {
        return gestorDatos.registrar(id, apellidos, nombres, email, p1, p2, p3);
    }

    public Estudiante modificarEstudiante(String id, String apellidos, String nombres, String email,
                                        double p1, double p2, double p3) {
        return gestorDatos.modificar(id, apellidos, nombres, email, p1, p2, p3);
    }

    public void eliminarEstudiante(String id) {
        gestorDatos.eliminar(id);
    }

    public Estudiante buscarPorId(String id) {
        return gestorDatos.buscarPorId(id);
    }

    public IteradorEstudiantes crearIterador(String criterio) {
        return catalogo.crearIterador(gestorDatos.obtenerTodos(), criterio);
    }

    public List<String> obtenerBitacora() {
        return bitacora.getEventos();
    }
}

