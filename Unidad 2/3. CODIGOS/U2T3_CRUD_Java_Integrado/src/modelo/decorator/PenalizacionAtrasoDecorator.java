package modelo.decorator;

import modelo.Estudiante;
import java.util.Locale;

/**
 * [PATRON DECORATOR - Participante: ConcreteDecorator (Decorador Concreto)]
 *
 * Descuenta los puntos de penalizacion acumulados por atrasos o faltas academicas
 * (piso 0.00).
 */
public class PenalizacionAtrasoDecorator extends CalculoNotaDecorator {

    public PenalizacionAtrasoDecorator(CalculoNota envoltorio) {
        super(envoltorio);
    }

    @Override
    public double calcularNotaFinal(Estudiante estudiante) {
        double previo = super.calcularNotaFinal(estudiante);
        if (estudiante.getPenalizacionAcumulada() > 0.0) {
            return acotarNota(previo - estudiante.getPenalizacionAcumulada());
        }
        return previo;
    }

    @Override
    public String describirCalculo(Estudiante estudiante) {
        String detallePrevio = super.describirCalculo(estudiante);
        double penalizacion = estudiante.getPenalizacionAcumulada();
        if (penalizacion > 0.0) {
            return detallePrevio + String.format(Locale.US, " - Penalizacion (-%.2f) => %.2f",
                penalizacion, calcularNotaFinal(estudiante));
        }
        return detallePrevio + " - Penalizacion (0.00)";
    }
}

