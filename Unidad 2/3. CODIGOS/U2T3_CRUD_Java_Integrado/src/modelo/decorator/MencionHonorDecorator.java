package modelo.decorator;

import modelo.Estudiante;
import java.util.Locale;

/**
 * [PATRON DECORATOR - Participante: ConcreteDecorator (Decorador Concreto)]
 *
 * Decorador de enriquecimiento descriptivo: agrega la etiqueta de Mencion de Honor
 * cuando el estudiante aprueba los tres parciales con nota final >= 18.00/20.
 */
public class MencionHonorDecorator extends CalculoNotaDecorator {
    public static final double UMBRAL_HONOR = 18.0;

    public MencionHonorDecorator(CalculoNota envoltorio) {
        super(envoltorio);
    }

    @Override
    public String describirCalculo(Estudiante estudiante) {
        String detallePrevio = super.describirCalculo(estudiante);
        double nota = calcularNotaFinal(estudiante);
        if (estudiante.puedeGenerarCertificado() && nota >= UMBRAL_HONOR) {
            return detallePrevio + String.format(Locale.US, " [MENCION DE HONOR ACADEMICO: %.2f/20]", nota);
        }
        return detallePrevio;
    }
}

