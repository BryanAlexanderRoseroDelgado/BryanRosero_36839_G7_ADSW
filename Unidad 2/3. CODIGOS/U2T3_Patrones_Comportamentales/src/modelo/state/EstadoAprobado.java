package modelo.state;

import modelo.Estudiante;
import java.util.Locale;

/**
 * [PATRON STATE - Participante: ConcreteState (Estado Concreto)]
 *
 * Estado correspondiente a estudiantes con promedio >= 14.00.
 */
public class EstadoAprobado implements EstadoResultado {

    @Override
    public String getResultado() {
        return "APROBADO";
    }

    @Override
    public boolean esAprobado() {
        return true;
    }

    @Override
    public String obtenerDetalle(Estudiante estudiante) {
        double diferencia = estudiante.getPromedio() - NOTA_MINIMA_APROBACION;
        return String.format(
            Locale.US,
            "APROBADO con promedio %.2f/20 (+%.2f sobre el minimo de %.2f).",
            estudiante.getPromedio(), diferencia, NOTA_MINIMA_APROBACION
        );
    }

    @Override
    public void evaluarTransicion(Estudiante estudiante) {
        if (estudiante.getPromedio() < NOTA_MINIMA_APROBACION) {
            estudiante.cambiarEstado(new EstadoNoAprobado());
        }
    }
}

