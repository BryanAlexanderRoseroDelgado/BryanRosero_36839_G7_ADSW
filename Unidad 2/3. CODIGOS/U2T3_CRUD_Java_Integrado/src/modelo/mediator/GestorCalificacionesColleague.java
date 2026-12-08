package modelo.mediator;

import modelo.Estudiante;

/**
 * [PATRON MEDIATOR - Participante: ConcreteColleague (Colega Concreto)]
 *
 * Modulo encargado de canalizar actualizaciones de calificaciones de los tres
 * parciales, rubros Composite y examenes de recuperacion hacia el mediador.
 */
public class GestorCalificacionesColleague extends ComponenteSistema {

    @Override
    public String getNombreComponente() {
        return "GestorCalificaciones";
    }

    public void notificarCalificacionActualizada(Estudiante estudiante, String detalle) {
        if (mediador != null) {
            mediador.notificar(this, EventoAcademico.NOTA_PARCIAL_REGISTRADA, estudiante, detalle);
        }
    }

    public void notificarRecuperacionAplicada(Estudiante estudiante, String detalle) {
        if (mediador != null) {
            mediador.notificar(this, EventoAcademico.RECUPERACION_APLICADA, estudiante, detalle);
        }
    }
}

