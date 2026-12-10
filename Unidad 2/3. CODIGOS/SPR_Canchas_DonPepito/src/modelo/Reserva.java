package modelo;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reserva de cancha con franja fija de 1 hora (RF-022, RF-023).
 */
public class Reserva {
    private final String id;
    private final String idCancha;
    private final String nombreCancha;
    private final String correoCliente;
    private final String fecha; // YYYY-MM-DD
    private final int horaInicio; // ej. 18 = 18:00 a 19:00
    private final double monto;
    private String estado; // pendiente_pago, confirmada, liberada

    public Reserva(String id, String idCancha, String nombreCancha, String correoCliente,
                   String fecha, int horaInicio, double monto) {
        this.id = id;
        this.idCancha = idCancha;
        this.nombreCancha = nombreCancha;
        this.correoCliente = correoCliente;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.monto = monto;
        this.estado = "pendiente_pago";
    }

    public String getId() { return id; }
    public String getIdCancha() { return idCancha; }
    public String getNombreCancha() { return nombreCancha; }
    public String getCorreoCliente() { return correoCliente; }
    public String getFecha() { return fecha; }
    public int getHoraInicio() { return horaInicio; }
    public double getMonto() { return monto; }
    public String getEstado() { return estado; }

    public void setEstado(String estado) { this.estado = estado; }

    public boolean ocupaHorario() {
        return "pendiente_pago".equals(estado) || "confirmada".equals(estado);
    }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("idCancha", idCancha);
        m.put("nombreCancha", nombreCancha);
        m.put("correoCliente", correoCliente);
        m.put("fecha", fecha);
        m.put("horaInicio", horaInicio);
        m.put("franja", String.format("%02d:00 - %02d:00", horaInicio, horaInicio + 1));
        m.put("monto", monto);
        m.put("estado", estado);
        return m;
    }
}
