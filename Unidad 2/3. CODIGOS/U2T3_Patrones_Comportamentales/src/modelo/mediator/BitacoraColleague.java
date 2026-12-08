package modelo.mediator;

import modelo.Estudiante;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * [PATRON MEDIATOR - Participante: ConcreteColleague (Colega Concreto)]
 *
 * Registra en bitacora los eventos coordinados por CentralAcademicaMediator.
 */
public class BitacoraColleague extends ColegaSistema {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final List<String> eventos = new ArrayList<>();

    @Override
    public String getNombre() {
        return "Bitacora";
    }

    public void registrar(ColegaSistema remitente, EventoSistema evento, Estudiante est, String detalle) {
        String id = est != null ? est.getId() : "N/A";
        String origen = remitente != null ? remitente.getNombre() : "Sistema";
        eventos.add(String.format("[%s] [%s] [%s] ID=%s -> %s",
            LocalDateTime.now().format(FORMATO), evento.name(), origen, id, detalle));
    }

    public List<String> getEventos() {
        return Collections.unmodifiableList(eventos);
    }
}

