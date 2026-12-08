package modelo.mediator;

import modelo.Estudiante;
import modelo.EstudianteRepositorio;

import java.util.List;
import java.util.Locale;

/**
 * [PATRON MEDIATOR - Participante: ConcreteColleague (Colega Concreto)]
 *
 * Gestiona las operaciones CRUD contra el repositorio y notifica al mediador.
 */
public class GestorDatosColleague extends ColegaSistema {
    private final EstudianteRepositorio repositorio;

    public GestorDatosColleague(EstudianteRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public String getNombre() {
        return "GestorDatos";
    }

    public Estudiante registrar(String id, String apellidos, String nombres, String email,
                                double p1, double p2, double p3) {
        Estudiante nuevo = new Estudiante(id, apellidos, nombres, email, p1, p2, p3);
        repositorio.registrar(nuevo);
        if (mediador != null) {
            mediador.notificar(
                this,
                EventoSistema.ESTUDIANTE_REGISTRADO,
                nuevo,
                String.format(Locale.US, "Registrado con promedio %.2f (%s)", nuevo.getPromedio(), nuevo.getResultado())
            );
        }
        return nuevo;
    }

    public Estudiante modificar(String id, String apellidos, String nombres, String email,
                                double p1, double p2, double p3) {
        Estudiante est = repositorio.obtenerPorId(id);
        String resultadoAnterior = est.getResultado();
        est.setApellidos(apellidos);
        est.setNombres(nombres);
        est.setEmail(email);
        est.setNotasParciales(p1, p2, p3);
        repositorio.actualizar(est);

        if (mediador != null) {
            String detalle = String.format(Locale.US, "Actualizado P1=%.2f, P2=%.2f, P3=%.2f -> Prom=%.2f (%s)",
                est.getNotaP1(), est.getNotaP2(), est.getNotaP3(), est.getPromedio(), est.getResultado());
            mediador.notificar(this, EventoSistema.ESTUDIANTE_MODIFICADO, est, detalle);
            if (!resultadoAnterior.equals(est.getResultado())) {
                mediador.notificar(
                    this,
                    EventoSistema.CAMBIO_ESTADO_RESULTADO,
                    est,
                    "Cambio de estado: " + resultadoAnterior + " -> " + est.getResultado()
                );
            }
        }
        return est;
    }

    public void eliminar(String id) {
        Estudiante existente = repositorio.obtenerPorId(id);
        repositorio.eliminar(id);
        if (mediador != null) {
            mediador.notificar(this, EventoSistema.ESTUDIANTE_ELIMINADO, existente, "Registro eliminado");
        }
    }

    public Estudiante buscarPorId(String id) {
        return repositorio.obtenerPorId(id);
    }

    public List<Estudiante> obtenerTodos() {
        return repositorio.obtenerTodos();
    }
}

