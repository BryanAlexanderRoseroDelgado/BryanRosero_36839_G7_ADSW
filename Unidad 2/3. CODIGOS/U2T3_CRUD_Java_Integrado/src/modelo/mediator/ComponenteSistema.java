package modelo.mediator;

/**
 * [PATRON MEDIATOR - Participante: Colleague (Colega Base)]
 *
 * Clase base para los modulos participantes que colaboran unicamente a traves
 * de una referencia al MediadorAcademico sin conocerse entre si.
 */
public abstract class ComponenteSistema {
    protected MediadorAcademico mediador;

    public void setMediador(MediadorAcademico mediador) {
        this.mediador = mediador;
    }

    public abstract String getNombreComponente();
}

