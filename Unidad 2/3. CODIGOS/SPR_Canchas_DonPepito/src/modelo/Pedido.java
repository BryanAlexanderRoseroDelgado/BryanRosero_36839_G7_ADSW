package modelo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pedido de tienda con reserva temporal de stock de 5 minutos (RF-030).
 */
public class Pedido {
    public static class Linea {
        private final String idProducto;
        private final String nombreProducto;
        private final int cantidad;
        private final double precioUnitario;

        public Linea(String idProducto, String nombreProducto, int cantidad, double precioUnitario) {
            this.idProducto = idProducto;
            this.nombreProducto = nombreProducto;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
        }

        public String getIdProducto() { return idProducto; }
        public String getNombreProducto() { return nombreProducto; }
        public int getCantidad() { return cantidad; }
        public double getPrecioUnitario() { return precioUnitario; }

        public Map<String, Object> toMap() {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("idProducto", idProducto);
            m.put("nombreProducto", nombreProducto);
            m.put("cantidad", cantidad);
            m.put("precioUnitario", precioUnitario);
            return m;
        }
    }

    private final String id;
    private final String correoCliente;
    private final String zonaEntrega;
    private final List<Linea> lineas;
    private final double total;
    private final String fechaCreacion; // YYYY-MM-DD
    private final long expiraReservaStockAtMs; // +5 min
    private String estado; // pendiente, confirmado, liberado

    public Pedido(String id, String correoCliente, String zonaEntrega,
                  List<Linea> lineas, double total, String fechaCreacion, long ahoraMs) {
        this.id = id;
        this.correoCliente = correoCliente;
        this.zonaEntrega = zonaEntrega;
        this.lineas = new ArrayList<>(lineas);
        this.total = Math.round(total * 100.0) / 100.0;
        this.fechaCreacion = fechaCreacion;
        this.expiraReservaStockAtMs = ahoraMs + 5 * 60 * 1000L;
        this.estado = "pendiente";
    }

    public String getId() { return id; }
    public String getCorreoCliente() { return correoCliente; }
    public String getZonaEntrega() { return zonaEntrega; }
    public List<Linea> getLineas() { return lineas; }
    public double getTotal() { return total; }
    public String getFechaCreacion() { return fechaCreacion; }
    public long getExpiraReservaStockAtMs() { return expiraReservaStockAtMs; }
    public String getEstado() { return estado; }

    public void setEstado(String estado) { this.estado = estado; }

    public Map<String, Object> toMap(long ahoraMs) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("correoCliente", correoCliente);
        m.put("zonaEntrega", zonaEntrega);
        m.put("total", total);
        m.put("fechaCreacion", fechaCreacion);
        m.put("estado", estado);
        long rest = "pendiente".equals(estado) ? Math.max(0, (expiraReservaStockAtMs - ahoraMs + 999) / 1000) : 0;
        m.put("segundosStockTemporal", rest);
        List<Map<String, Object>> ls = new ArrayList<>();
        for (Linea l : lineas) ls.add(l.toMap());
        m.put("lineas", ls);
        return m;
    }
}
