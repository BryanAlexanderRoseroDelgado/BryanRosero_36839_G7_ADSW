package modelo.state;

import modelo.Estudiante;

/**
 * Auxiliar interno del paquete state para evitar duplicacion de las reglas
 * de transicion cuando el estudiante completa los tres parciales.
 */
final class EstadoTransicionHelper {
    private EstadoTransicionHelper() {}

    static void transicionarDesdeEvaluacionCompleta(Estudiante estudiante) {
        int registrados = estudiante.contarParcialesRegistrados();
        if (registrados == 0) {
            estudiante.cambiarEstado(new EstadoSinCalificar());
            return;
        }
        if (registrados < 3) {
            estudiante.cambiarEstado(new EstadoEnCurso());
            return;
        }
        transicionarConTresParciales(estudiante);
    }

    static void transicionarConTresParciales(Estudiante estudiante) {
        double promedio = estudiante.calcularPromedioTresParciales();
        if (promedio >= EstadoAcademico.NOTA_APROBACION) {
            estudiante.cambiarEstado(new EstadoAprobado());
            return;
        }
        if (promedio >= EstadoAcademico.NOTA_MINIMA_SUPLETORIO) {
            Double supletorio = estudiante.getNotaSupletorio();
            if (supletorio != null) {
                if (supletorio >= EstadoAcademico.NOTA_APROBACION) {
                    estudiante.cambiarEstado(new EstadoAprobado());
                } else {
                    estudiante.cambiarEstado(new EstadoReprobado());
                }
            } else {
                estudiante.cambiarEstado(new EstadoSupletorio());
            }
            return;
        }
        estudiante.cambiarEstado(new EstadoReprobado());
    }
}

