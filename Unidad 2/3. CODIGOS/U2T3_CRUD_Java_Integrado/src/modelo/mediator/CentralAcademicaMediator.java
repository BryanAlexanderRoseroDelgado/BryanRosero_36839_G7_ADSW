package modelo.mediator;

import modelo.Estudiante;

/**
 * [PATRON MEDIATOR - Participante: ConcreteMediator (Mediador Concreto)]
 *
 * Orquesta las interacciones entre persistencia, calificaciones, motor de estados,
 * servicio de alertas y bitacora de auditoria sin acoplamiento directo entre colegas.
 */
public class CentralAcademicaMediator implements MediadorAcademico {
    private final GestorPersistenciaColleague persistencia;
    private final GestorCalificacionesColleague calificaciones;
    private final MotorEstadoColleague motorEstado;
    private final ServicioAlertasColleague servicioAlertas;
    private final BitacoraAuditoriaColleague bitacora;

    public CentralAcademicaMediator(
            GestorPersistenciaColleague persistencia,
            GestorCalificacionesColleague calificaciones,
            MotorEstadoColleague motorEstado,
            ServicioAlertasColleague servicioAlertas,
            BitacoraAuditoriaColleague bitacora) {
        this.persistencia = persistencia;
        this.calificaciones = calificaciones;
        this.motorEstado = motorEstado;
        this.servicioAlertas = servicioAlertas;
        this.bitacora = bitacora;

        this.persistencia.setMediador(this);
        this.calificaciones.setMediador(this);
        this.motorEstado.setMediador(this);
        this.servicioAlertas.setMediador(this);
        this.bitacora.setMediador(this);
    }

    @Override
    public void notificar(ComponenteSistema remitente, EventoAcademico evento, Estudiante estudiante, String detalle) {
        // Todos los eventos relevantes quedan registrados en la bitacora de auditoria
        bitacora.registrarEvento(remitente, evento, estudiante, detalle);

        switch (evento) {
            case ESTUDIANTE_REGISTRADO -> {
                motorEstado.recalcularEstado(estudiante);
                servicioAlertas.evaluarRiesgoAcademico(estudiante);
            }
            case NOTA_PARCIAL_REGISTRADA -> {
                motorEstado.recalcularEstado(estudiante);
                persistencia.persistirActualizacion(estudiante, false);
                servicioAlertas.evaluarRiesgoAcademico(estudiante);
            }
            case RECUPERACION_APLICADA -> {
                persistencia.persistirActualizacion(estudiante, false);
                servicioAlertas.evaluarRiesgoAcademico(estudiante);
            }
            case ESTUDIANTE_MODIFICADO -> {
                // La persistencia ya guardo el registro y la bitacora lo audito
            }
            case ESTUDIANTE_ELIMINADO, CAMBIO_ESTADO, ALERTA_RIESGO -> {
                // Eventos terminales auditados en bitacora
            }
        }
    }
}

