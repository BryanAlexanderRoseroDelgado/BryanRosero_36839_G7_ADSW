package modelo.decorator;

import modelo.Estudiante;
import java.util.Locale;

/**
 * [PATRON DECORATOR - Participante: ConcreteDecorator (Decorador Concreto)]
 *
 * Agrega un bono de +0.50 puntos (tope 20.00) si el estudiante cumple con
 * asistencia destacada (>= 90%).
 */
public class BonoAsistenciaDecorator extends CalculoNotaDecorator {
    public static final double BONO_ASISTENCIA = 0.50;

    public BonoAsistenciaDecorator(CalculoNota envoltorio) {
        super(envoltorio);
    }

    @Override
    public double calcularNotaFinal(Estudiante estudiante) {
        double previo = super.calcularNotaFinal(estudiante);
        if (estudiante.isAsistenciaDestacada()) {
            return acotarNota(previo + BONO_ASISTENCIA);
        }
        return previo;
    }

    @Override
    public String describirCalculo(Estudiante estudiante) {
        String detallePrevio = super.describirCalculo(estudiante);
        if (estudiante.isAsistenciaDestacada()) {
            return detallePrevio + String.format(Locale.US, " + Bono Asistencia (+%.2f) => %.2f",
                BONO_ASISTENCIA, calcularNotaFinal(estudiante));
        }
        return detallePrevio + " + Bono Asistencia (No aplica)";
    }
}

