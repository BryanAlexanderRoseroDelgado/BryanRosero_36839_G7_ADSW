package modelo.mediator;

import modelo.Estudiante;
import modelo.EstudianteRepositorio;

/**
 * [PATRON MEDIATOR - Participante: ConcreteColleague (Colega Concreto)]
 *
 * Encargado exclusivamente de la sincronizacion con el repositorio de archivo
 * cuando el mediador coordina cambios en el ciclo de vida de un estudiante.
 */
public class GestorPersistenciaColleague extends ComponenteSistema {
    private final EstudianteRepositorio repositorio;

    public GestorPersistenciaColleague(EstudianteRepositorio repositorio) {
        if (repositorio == null) {
            throw new IllegalArgumentException("El repositorio no puede ser nulo.");
        }
        this.repositorio = repositorio;
    }

    @Override
    public String getNombreComponente() {
        return "GestorPersistencia";
    }

    public void guardarNuevo(Estudiante estudiante) {
        repositorio.registrar(estudiante);
        if (mediador != null) {
            mediador.notificar(this, EventoAcademico.ESTUDIANTE_REGISTRADO, estudiante,
                "Estudiante registrado con promedio " + estudiante.getPromedio() + " (" + estudiante.getResultado() + ")");
        }
    }

    public void persistirActualizacion(Estudiante estudiante, boolean emitirEventoModificado) {
        repositorio.actualizar(estudiante);
        if (emitirEventoModificado && mediador != null) {
            mediador.notificar(this, EventoAcademico.ESTUDIANTE_MODIFICADO, estudiante,
                "Datos actualizados en repositorio");
        }
    }

    public void eliminar(String id) {
        Estudiante existente = repositorio.obtenerPorId(id);
        repositorio.eliminar(id);
        if (mediador != null) {
            mediador.notificar(this, EventoAcademico.ESTUDIANTE_ELIMINADO, existente,
                "Estudiante eliminado del registro");
        }
    }
}

