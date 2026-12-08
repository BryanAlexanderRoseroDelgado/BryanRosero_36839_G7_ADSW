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
 * Registra una bitacora cronologica de auditoria de todas las operaciones y
 * eventos coordinados por el mediador central.
 */
public class BitacoraAuditoriaColleague extends ComponenteSistema {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final List<String> registros = new ArrayList<>();

    @Override
    public String getNombreComponente() {
        return "BitacoraAuditoria";
    }

    public void registrarEvento(ComponenteSistema remitente, EventoAcademico evento, Estudiante estudiante, String detalle) {
        String idEst = estudiante != null ? estudiante.getId() : "N/A";
        String origen = remitente != null ? remitente.getNombreComponente() : "Sistema";
        String linea = String.format(
            "[%s] [%s] [%s] Estudiante=%s -> %s",
            LocalDateTime.now().format(FORMATO_FECHA),
            evento.name(),
            origen,
            idEst,
            detalle == null ? "" : detalle
        );
        registros.add(linea);
    }

    public List<String> getRegistros() {
        return Collections.unmodifiableList(registros);
    }
}

