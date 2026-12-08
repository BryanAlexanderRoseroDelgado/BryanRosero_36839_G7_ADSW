package modelo.mediator;

/**
 * [PATRON MEDIATOR - Participante: Colleague (Colega Base)]
 *
 * Cada modulo participante conoce unicamente al MediadorAcademico
 * y no mantiene referencias directas hacia los demas colegas.
 */
public abstract class ColegaSistema {
    protected MediadorAcademico mediador;

    public void setMediador(MediadorAcademico mediador) {
        this.mediador = mediador;
    }

    public abstract String getNombre();
}

