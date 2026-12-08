package modelo.state;

import modelo.Estudiante;
import java.util.Locale;

/**
 * [PATRON STATE - Participante: ConcreteState (Estado Concreto)]
 *
 * Estado correspondiente a estudiantes con promedio < 14.00.
 */
public class EstadoNoAprobado implements EstadoResultado {

    @Override
    public String getResultado() {
        return "NO APROBADO";
    }

    @Override
    public boolean esAprobado() {
        return false;
    }

    @Override
    public String obtenerDetalle(Estudiante estudiante) {
        double faltante = NOTA_MINIMA_APROBACION - estudiante.getPromedio();
        return String.format(
            Locale.US,
            "NO APROBADO con promedio %.2f/20 (faltaron %.2f puntos para alcanzar %.2f).",
            estudiante.getPromedio(), faltante, NOTA_MINIMA_APROBACION
        );
    }

    @Override
    public void evaluarTransicion(Estudiante estudiante) {
        if (estudiante.getPromedio() >= NOTA_MINIMA_APROBACION) {
            estudiante.cambiarEstado(new EstadoAprobado());
        }
    }
}

