package modelo.state;

import modelo.Estudiante;
import modelo.composite.ComponenteEvaluacion;
import java.util.Locale;

/**
 * [PATRON STATE - Participante: ConcreteState (Estado Concreto)]
 *
 * Estado terminal positivo: el estudiante completo los 3 parciales con promedio
 * igual o superior a 14.00/20, o aprobo satisfactoriamente el examen supletorio.
 */
public class EstadoAprobado implements EstadoAcademico {

    @Override
    public String getNombreEstado() {
        return "APROBADO";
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
            "El estudiante ya se encuentra en estado APROBADO y no requiere examen de recuperacion."
        );
    }

    @Override
    public boolean puedeGenerarCertificado() {
        return true;
    }

    @Override
    public String obtenerDiagnostico(Estudiante estudiante) {
        double promedio = estudiante.calcularPromedioTresParciales();
        if (estudiante.getNotaSupletorio() != null) {
            return String.format(
                Locale.US,
                "Aprobado mediante supletorio (Nota supletorio: %.2f/20, Promedio previo 3 parciales: %.2f/20).",
                estudiante.getNotaSupletorio(), promedio
            );
        }
        return String.format(
            Locale.US,
            "Aprobado directamente con promedio de %.2f/20 en los tres parciales.",
            promedio
        );
    }

    @Override
    public void evaluarTransicion(Estudiante estudiante) {
        EstadoTransicionHelper.transicionarDesdeEvaluacionCompleta(estudiante);
    }
}

