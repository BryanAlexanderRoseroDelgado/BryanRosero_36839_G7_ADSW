package modelo.mediator;

import modelo.Estudiante;

/**
 * [PATRON MEDIATOR - Participante: Mediator (Mediador)]
 *
 * Define la interfaz de comunicacion centralizada entre los distintos modulos
 * del sistema academico (persistencia, calificaciones, motor de estados,
 * alertas tempranas y bitacora de auditoria).
 *
 * Justificacion: Evita una malla de dependencias directa todos-contra-todos
 * cuando el registro o modificacion de notas debe disparar simultaneamente
 * transiciones de estado, validacion de riesgo, auditoria y persistencia.
 */
public interface MediadorAcademico {

    void notificar(ComponenteSistema remitente, EventoAcademico evento, Estudiante estudiante, String detalle);
}

