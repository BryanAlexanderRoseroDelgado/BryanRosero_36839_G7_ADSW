package modelo.state;

import modelo.Estudiante;
import modelo.composite.ComponenteEvaluacion;

/**
 * [PATRON STATE - Participante: ConcreteState (Estado Concreto)]
 *
 * Estado inicial cuando el estudiante no tiene ninguno de los tres parciales registrados.
 */
public class EstadoSinCalificar implements EstadoAcademico {

    @Override
    public String getNombreEstado() {
        return "SIN_CALIFICAR";
    }

    @Override
    public void registrarParcial(Estudiante estudiante, int numeroParcial, ComponenteEvaluacion evaluacion) {
        estudiante.asignarEvaluacionParcial(numeroParcial, evaluacion);
        estudiante.setNotaSupletorio(null);
        evaluarTransicion(estudiante);
    }

    @Override
    public void aplicarRecuperacion(Estudiante estudiante, double notaSupletorio) {
        throw new IllegalStateException(
            "No se puede registrar supletorio: el estudiante aun no tiene calificaciones en los 3 parciales."
        );
    }

    @Override
    public boolean puedeGenerarCertificado() {
        return false;
    }

    @Override
    public String obtenerDiagnostico(Estudiante estudiante) {
        return "Sin calificaciones registradas. Ingrese notas de Primer, Segundo y Tercer Parcial.";
    }

    @Override
    public void evaluarTransicion(Estudiante estudiante) {
        int registrados = estudiante.contarParcialesRegistrados();
        if (registrados == 0) {
            return;
        }
        if (registrados < 3) {
            estudiante.cambiarEstado(new EstadoEnCurso());
            return;
        }
        EstadoTransicionHelper.transicionarConTresParciales(estudiante);
    }
}

