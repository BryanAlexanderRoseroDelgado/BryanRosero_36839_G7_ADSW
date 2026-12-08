package modelo.state;

import modelo.Estudiante;
import modelo.composite.ComponenteEvaluacion;
import java.util.Locale;

/**
 * [PATRON STATE - Participante: ConcreteState (Estado Concreto)]
 *
 * Representa al estudiante que ya posee 1 o 2 parciales registrados,
 * pero aun tiene pendiente completar el ciclo de 3 parciales.
 */
public class EstadoEnCurso implements EstadoAcademico {

    @Override
    public String getNombreEstado() {
        return "EN_CURSO";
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
            "No se puede aplicar recuperacion mientras existan parciales pendientes por registrar."
        );
    }

    @Override
    public boolean puedeGenerarCertificado() {
        return false;
    }

    @Override
    public String obtenerDiagnostico(Estudiante estudiante) {
        int registrados = estudiante.contarParcialesRegistrados();
        double sumaActual = estudiante.sumarNotasParcialesRegistrados();
        double puntosRequeridos = (NOTA_APROBACION * 3.0) - sumaActual;
        int faltantes = 3 - registrados;
        double promedioRequeridoRestante = faltantes > 0 ? Math.max(0.0, puntosRequeridos / faltantes) : 0.0;

        if (promedioRequeridoRestante > 20.0) {
            return String.format(
                Locale.US,
                "En curso (%d/3 parciales). Promedio parcial actual: %.2f/20. " +
                "Requiere %.2f en el %s restante para aprobar directo (riesgo de supletorio/reprobacion).",
                registrados, estudiante.calcularPromedioParcialesRegistrados(),
                promedioRequeridoRestante, faltantes == 1 ? "parcial" : "promedio de parciales"
            );
        }
        return String.format(
            Locale.US,
            "En curso (%d/3 parciales). Promedio parcial actual: %.2f/20. " +
            "Necesita al menos %.2f/20 en %s para aprobar con %.2f.",
            registrados, estudiante.calcularPromedioParcialesRegistrados(),
            promedioRequeridoRestante, faltantes == 1 ? "el parcial faltante" : "cada parcial restante",
            NOTA_APROBACION
        );
    }

    @Override
    public void evaluarTransicion(Estudiante estudiante) {
        int registrados = estudiante.contarParcialesRegistrados();
        if (registrados == 0) {
            estudiante.cambiarEstado(new EstadoSinCalificar());
        } else if (registrados == 3) {
            EstadoTransicionHelper.transicionarConTresParciales(estudiante);
        }
    }
}

