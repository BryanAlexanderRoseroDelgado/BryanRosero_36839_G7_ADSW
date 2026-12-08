package modelo.decorator;

import modelo.Estudiante;

/**
 * [PATRON DECORATOR - Participante: Decorator (Decorador Abstracto)]
 *
 * Mantiene una referencia al CalculoNota envuelto y delega en el las
 * operaciones antes o despues de aplicar su propio ajuste academico.
 */
public abstract class CalculoNotaDecorator implements CalculoNota {
    protected final CalculoNota envoltorio;

    protected CalculoNotaDecorator(CalculoNota envoltorio) {
        if (envoltorio == null) {
            throw new IllegalArgumentException("El componente CalculoNota envuelto no puede ser nulo.");
        }
        this.envoltorio = envoltorio;
    }

    @Override
    public double calcularNotaFinal(Estudiante estudiante) {
        return envoltorio.calcularNotaFinal(estudiante);
    }

    @Override
    public String describirCalculo(Estudiante estudiante) {
        return envoltorio.describirCalculo(estudiante);
    }

    protected static double acotarNota(double valor) {
        return Estudiante.redondearDosDecimales(Math.max(0.0, Math.min(20.0, valor)));
    }
}
