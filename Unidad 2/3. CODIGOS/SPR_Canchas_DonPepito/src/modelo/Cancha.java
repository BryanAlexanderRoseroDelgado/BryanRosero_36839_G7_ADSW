package modelo;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cancha deportiva disponible para reservas en franjas de 1 hora (RF-022, RF-023).
 */
public class Cancha {
    private final String id;
    private final String nombre;
    private final String tipo;
    private final double tarifaHora;
    private final int horaApertura;
    private final int horaCierre;

    public Cancha(String id, String nombre, String tipo, double tarifaHora, int horaApertura, int horaCierre) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.tarifaHora = tarifaHora;
        this.horaApertura = horaApertura;
        this.horaCierre = horaCierre;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
    public double getTarifaHora() { return tarifaHora; }
    public int getHoraApertura() { return horaApertura; }
    public int getHoraCierre() { return horaCierre; }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("nombre", nombre);
        m.put("tipo", tipo);
        m.put("tarifaHora", tarifaHora);
        m.put("horaApertura", horaApertura);
        m.put("horaCierre", horaCierre);
        return m;
    }
}
