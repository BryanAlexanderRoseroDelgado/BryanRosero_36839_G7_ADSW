package patrones.state;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contexto del patrón State: inicia en "pendiente" (RF-038), expira a los 15 minutos
 * liberando el pedido (RF-030) o reserva (RF-022), y protege RF-040.
 */
public class Pago {
    private final String idPago;
    private final String tipoRecurso; // PEDIDO o RESERVA
    private final String idRecursoAsociado;
    private final String correoCliente;
    private final String metodoPago; // EFECTIVO o TRANSFERENCIA
    private final double monto;
    private final String fecha; // YYYY-MM-DD
    private final long creadoAtMs;
    private final long expiraAtMs; // +15 min
    private String referenciaBanco = "";
    private String marcaTiempo = "";
    private String motivo = "";
    private boolean recursoLiberado;
    private EstadoPago estadoActual;

    public Pago(String idPago, String tipoRecurso, String idRecursoAsociado,
                String correoCliente, String metodoPago, double monto,
                String fecha, long ahoraMs) {
        this.idPago = idPago;
        this.tipoRecurso = tipoRecurso;
        this.idRecursoAsociado = idRecursoAsociado;
        this.correoCliente = correoCliente;
        this.metodoPago = metodoPago.toUpperCase();
        this.monto = Math.round(monto * 100.0) / 100.0;
        this.fecha = fecha;
        this.creadoAtMs = ahoraMs;
        this.expiraAtMs = ahoraMs + 15 * 60 * 1000L;
        this.estadoActual = new EstadoPagoPendiente();
    }

    public void cambiarEstado(EstadoPago nuevoEstado) {
        this.estadoActual = nuevoEstado;
    }

    public void confirmar(boolean validadoBancariamente, String referenciaBanco, String marcaTiempo) {
        estadoActual.confirmar(this, validadoBancariamente, referenciaBanco, marcaTiempo);
    }

    public void rechazar(String motivo) {
        estadoActual.rechazar(this, motivo);
    }

    public void expirarPorTiempo() {
        estadoActual.expirarPorTiempo(this);
    }

    public void reembolsar() {
        estadoActual.reembolsar(this);
    }

    public String obtenerNombreEstado() { return estadoActual.nombreEstado(); }
    public String getIdPago() { return idPago; }
    public String getTipoRecurso() { return tipoRecurso; }
    public String getIdRecursoAsociado() { return idRecursoAsociado; }
    public String getCorreoCliente() { return correoCliente; }
    public String getMetodoPago() { return metodoPago; }
    public double getMonto() { return monto; }
    public String getFecha() { return fecha; }
    public long getCreadoAtMs() { return creadoAtMs; }
    public long getExpiraAtMs() { return expiraAtMs; }
    public String getReferenciaBanco() { return referenciaBanco; }
    public String getMarcaTiempo() { return marcaTiempo; }
    public String getMotivo() { return motivo; }
    public boolean isRecursoLiberado() { return recursoLiberado; }

    public void registrarComprobante(String referenciaBanco, String marcaTiempo) {
        this.referenciaBanco = referenciaBanco == null ? "" : referenciaBanco;
        this.marcaTiempo = marcaTiempo == null ? "" : marcaTiempo;
    }

    public void registrarMotivo(String motivo) {
        this.motivo = motivo == null ? "" : motivo;
    }

    public void liberarRecursoAsociado() {
        this.recursoLiberado = true;
    }

    public Map<String, Object> toMap(long ahoraMs) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("idPago", idPago);
        m.put("tipoRecurso", tipoRecurso);
        m.put("idRecursoAsociado", idRecursoAsociado);
        m.put("correoCliente", correoCliente);
        m.put("metodoPago", metodoPago);
        m.put("monto", monto);
        m.put("fecha", fecha);
        m.put("estado", obtenerNombreEstado());
        m.put("claseEstado", estadoActual.getClass().getSimpleName());
        m.put("referenciaBanco", referenciaBanco);
        m.put("marcaTiempo", marcaTiempo);
        m.put("motivo", motivo);
        m.put("recursoLiberado", recursoLiberado);
        long rest = "pendiente".equals(obtenerNombreEstado())
            ? Math.max(0, (expiraAtMs - ahoraMs + 999) / 1000)
            : 0;
        m.put("segundosParaExpirar", rest);
        return m;
    }
}
