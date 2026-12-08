package modelo.mediator;

import modelo.Estudiante;

/**
 * [PATRON MEDIATOR - Participante: Mediator (Mediador)]
 *
 * Interfaz de comunicacion centralizada entre los modulos del CRUD
 * (persistencia, evaluador de estado, catalogo de iteradores y bitacora).
 */
public interface MediadorAcademico {
    void notificar(ColegaSistema remitente, EventoSistema evento, Estudiante estudiante, String detalle);
}

