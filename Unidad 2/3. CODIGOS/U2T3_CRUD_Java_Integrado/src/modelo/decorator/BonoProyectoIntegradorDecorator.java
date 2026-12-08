package modelo.decorator;

import modelo.Estudiante;
import java.util.Locale;

/**
 * [PATRON DECORATOR - Participante: ConcreteDecorator (Decorador Concreto)]
 *
 * Agrega un bono de +1.00 punto (tope 20.00) por culminacion del Proyecto Integrador.
 */
public class BonoProyectoIntegradorDecorator extends CalculoNotaDecorator {
    public static final double BONO_PROYECTO = 1.00;

    public BonoProyectoIntegradorDecorator(CalculoNota envoltorio) {
        super(envoltorio);
    }

    @Override
    public double calcularNotaFinal(Estudiante estudiante) {
        double previo = super.calcularNotaFinal(estudiante);
        if (estudiante.isProyectoIntegrador()) {
            return acotarNota(previo + BONO_PROYECTO);
        }
        return previo;
    }

    @Override
    public String describirCalculo(Estudiante estudiante) {
        String detallePrevio = super.describirCalculo(estudiante);
        if (estudiante.isProyectoIntegrador()) {
            return detallePrevio + String.format(Locale.US, " + Bono Proyecto (+%.2f) => %.2f",
                BONO_PROYECTO, calcularNotaFinal(estudiante));
        }
        return detallePrevio + " + Bono Proyecto (No aplica)";
    }
}

