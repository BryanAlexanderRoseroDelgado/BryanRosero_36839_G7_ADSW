package modelo.mediator;

import modelo.Estudiante;

/**
 * [PATRON MEDIATOR - Participante: ConcreteColleague (Colega Concreto)]
 *
 * Verifica y sincroniza el estado academico (patron State) del estudiante
 * cuando ocurren eventos de registro o modificacion.
 */
public class EvaluadorEstadoColleague extends ColegaSistema {

    @Override
    public String getNombre() {
        return "EvaluadorEstado";
    }

    public void sincronizarEstado(Estudiante estudiante) {
        if (estudiante != null) {
            estudiante.evaluarEstado();
        }
    }
}

