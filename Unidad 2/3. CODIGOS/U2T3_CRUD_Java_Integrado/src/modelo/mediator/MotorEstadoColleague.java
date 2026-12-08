package modelo.mediator;

import modelo.Estudiante;
import java.util.Locale;

/**
 * [PATRON MEDIATOR - Participante: ConcreteColleague (Colega Concreto)]
 *
 * Ejecuta la evaluacion del estado academico (patron State) ante eventos de
 * registro o cambio de notas y notifica al mediador si ocurrio una transicion.
 */
public class MotorEstadoColleague extends ComponenteSistema {

    @Override
    public String getNombreComponente() {
        return "MotorEstado";
    }

    public void recalcularEstado(Estudiante estudiante) {
        if (estudiante == null) {
            return;
        }
        String estadoAnterior = estudiante.getNombreEstado();
        estudiante.evaluarEstado();
        String estadoNuevo = estudiante.getNombreEstado();
        if (!estadoAnterior.equals(estadoNuevo) && mediador != null) {
            mediador.notificar(
                this,
                EventoAcademico.CAMBIO_ESTADO,
                estudiante,
                String.format(Locale.US, "Transicion de %s -> %s (Promedio: %.2f, Resultado: %s)",
                    estadoAnterior, estadoNuevo, estudiante.getPromedio(), estudiante.getResultado())
            );
        }
    }
}

