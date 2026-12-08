package modelo.state;

import modelo.Estudiante;
import modelo.composite.ActividadEvaluada;
import modelo.composite.ComponenteEvaluacion;
import java.util.Locale;

/**
 * [PATRON STATE - Participante: ConcreteState (Estado Concreto)]
 *
 * Estado intermedio de recuperacion: el estudiante completo los 3 parciales con
 * promedio en el rango [9.00, 14.00) y tiene habilitado rendir examen supletorio.
 */
public class EstadoSupletorio implements EstadoAcademico {

    @Override
    public String getNombreEstado() {
        return "SUPLETORIO";
    }

    @Override
    public void registrarParcial(Estudiante estudiante, int numeroParcial, ComponenteEvaluacion evaluacion) {
        estudiante.asignarEvaluacionParcial(numeroParcial, evaluacion);
        estudiante.setNotaSupletorio(null);
        evaluarTransicion(estudiante);
    }

    @Override
    public void aplicarRecuperacion(Estudiante estudiante, double notaSupletorio) {
        ActividadEvaluada.validarNota(notaSupletorio);
        estudiante.setNotaSupletorio(notaSupletorio);
        if (notaSupletorio >= NOTA_APROBACION) {
            estudiante.cambiarEstado(new EstadoAprobado());
        } else {
            estudiante.cambiarEstado(new EstadoReprobado());
        }
    }

    @Override
    public boolean puedeGenerarCertificado() {
        return false;
    }

    @Override
    public String obtenerDiagnostico(Estudiante estudiante) {
        return String.format(
            Locale.US,
            "En Supletorio (promedio 3 parciales: %.2f/20). Debe rendir recuperacion y obtener >= %.2f/20 para aprobar.",
            estudiante.calcularPromedioTresParciales(), NOTA_APROBACION
        );
    }

    @Override
    public void evaluarTransicion(Estudiante estudiante) {
        EstadoTransicionHelper.transicionarDesdeEvaluacionCompleta(estudiante);
    }
}

