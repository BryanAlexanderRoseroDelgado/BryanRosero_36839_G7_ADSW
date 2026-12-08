package modelo.mediator;

import modelo.Estudiante;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * [PATRON MEDIATOR - Participante: ConcreteColleague (Colega Concreto)]
 *
 * Evalua el riesgo academico tras cambios en notas o estados y genera alertas
 * tempranas sin acoplarse al controlador ni al repositorio.
 */
public class ServicioAlertasColleague extends ComponenteSistema {
    private final List<String> alertas = new ArrayList<>();

    @Override
    public String getNombreComponente() {
        return "ServicioAlertas";
    }

    public void evaluarRiesgoAcademico(Estudiante estudiante) {
        if (estudiante == null || !estudiante.tieneTresParcialesRegistrados()) {
            return;
        }
        double promedio = estudiante.getPromedio();
        String alerta = null;
        if (promedio < 9.0) {
            alerta = String.format(
                Locale.US,
                "[ALERTA CRITICA] %s (%s %s): promedio %.2f/20 < 9.00 -> NO APROBADO (sin derecho a supletorio).",
                estudiante.getId(), estudiante.getApellidos(), estudiante.getNombres(), promedio
            );
        } else if (promedio < 14.0 && !"APROBADO".equals(estudiante.getNombreEstado())) {
            alerta = String.format(
                Locale.US,
                "[ALERTA SUPLETORIO] %s (%s %s): promedio %.2f/20 < 14.00 -> %s (requiere >= 14.00 en recuperacion).",
                estudiante.getId(), estudiante.getApellidos(), estudiante.getNombres(),
                promedio, estudiante.getResultado()
            );
        }

        if (alerta != null) {
            alertas.add(alerta);
            if (mediador != null) {
                mediador.notificar(this, EventoAcademico.ALERTA_RIESGO, estudiante, alerta);
            }
        }
    }

    public List<String> getAlertas() {
        return Collections.unmodifiableList(alertas);
    }

    public void limpiarAlertas() {
        alertas.clear();
    }
}

