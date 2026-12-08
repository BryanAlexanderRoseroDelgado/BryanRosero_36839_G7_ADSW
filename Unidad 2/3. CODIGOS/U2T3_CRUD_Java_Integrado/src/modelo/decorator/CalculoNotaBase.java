package modelo.decorator;

import modelo.Estudiante;
import java.util.Locale;

/**
 * [PATRON DECORATOR - Participante: ConcreteComponent (Componente Concreto)]
 *
 * Implementacion base del calculo academico: utiliza el promedio calculado de
 * los tres parciales (P1 + P2 + P3) / 3 con dos decimales.
 */
public class CalculoNotaBase implements CalculoNota {

    @Override
    public double calcularNotaFinal(Estudiante estudiante) {
        if (estudiante == null) {
            throw new IllegalArgumentException("El estudiante no puede ser nulo.");
        }
        double promedioParciales = estudiante.getPromedio();
        Double supletorio = estudiante.getNotaSupletorio();
        if (supletorio != null && supletorio >= 14.0 && promedioParciales < 14.0) {
            return Estudiante.redondearDosDecimales(Math.min(20.0, Math.max(14.0, (promedioParciales + supletorio) / 2.0)));
        }
        return promedioParciales;
    }

    @Override
    public String describirCalculo(Estudiante estudiante) {
        double base = calcularNotaFinal(estudiante);
        return String.format(Locale.US, "Promedio Base (P1+P2+P3)/3: %.2f/20 [%s]", base, estudiante.getResultado());
    }
}
