package modelo.state;

import modelo.Estudiante;
import modelo.composite.ComponenteEvaluacion;
import java.util.Locale;

/**
 * [PATRON STATE - Participante: ConcreteState (Estado Concreto)]
 *
 * Estado terminal negativo: el estudiante obtuvo promedio inferior a 9.00/20 en
 * los tres parciales o no alcanzo la nota minima en el examen supletorio.
 */
public class EstadoReprobado implements EstadoAcademico {

    @Override
    public String getNombreEstado() {
        return "REPROBADO";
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
            "El estudiante se encuentra REPROBADO (promedio insuficiente o supletorio ya fallido)."
        );
    }

    @Override
    public boolean puedeGenerarCertificado() {
        return false;
    }

    @Override
    public String obtenerDiagnostico(Estudiante estudiante) {
        if (estudiante.getNotaSupletorio() != null) {
            return String.format(
                Locale.US,
                "Reprobado tras supletorio (Nota supletorio: %.2f/20 < %.2f/20).",
                estudiante.getNotaSupletorio(), NOTA_APROBACION
            );
        }
        return String.format(
            Locale.US,
            "Reprobado directamente (promedio 3 parciales: %.2f/20 < %.2f/20 minimo para supletorio).",
            estudiante.calcularPromedioTresParciales(), NOTA_MINIMA_SUPLETORIO
        );
    }

    @Override
    public void evaluarTransicion(Estudiante estudiante) {
        EstadoTransicionHelper.transicionarDesdeEvaluacionCompleta(estudiante);
    }
}

