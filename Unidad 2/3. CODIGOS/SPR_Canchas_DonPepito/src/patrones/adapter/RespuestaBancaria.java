package patrones.adapter;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Respuesta normalizada retornada por ServicioBancario (RF-040, RNF-020).
 */
public class RespuestaBancaria {
    private final boolean confirmado;
    private final String referenciaBanco;
    private final String codigoEstado;
    private final String mensaje;
    private final String marcaTiempo;
    private final int intentosRealizados;
    private final boolean desdeCacheIdempotente;

    public RespuestaBancaria(boolean confirmado, String referenciaBanco, String codigoEstado,
                             String mensaje, int intentosRealizados, boolean desdeCacheIdempotente) {
        this.confirmado = confirmado;
        this.referenciaBanco = referenciaBanco;
        this.codigoEstado = codigoEstado;
        this.mensaje = mensaje;
        this.marcaTiempo = Instant.now().toString();
        this.intentosRealizados = intentosRealizados;
        this.desdeCacheIdempotente = desdeCacheIdempotente;
    }

    public boolean isConfirmado() { return confirmado; }
    public String getReferenciaBanco() { return referenciaBanco; }
    public String getCodigoEstado() { return codigoEstado; }
    public String getMensaje() { return mensaje; }
    public String getMarcaTiempo() { return marcaTiempo; }
    public int getIntentosRealizados() { return intentosRealizados; }
    public boolean isDesdeCacheIdempotente() { return desdeCacheIdempotente; }

    public RespuestaBancaria comoReusoIdempotente() {
        return new RespuestaBancaria(confirmado, referenciaBanco, codigoEstado,
            mensaje + " (Idempotencia RF-040: confirmación previa reutilizada)", 0, true);
    }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("confirmado", confirmado);
        m.put("referenciaBanco", referenciaBanco);
        m.put("codigoEstado", codigoEstado);
        m.put("mensaje", mensaje);
        m.put("marcaTiempo", marcaTiempo);
        m.put("intentosRealizados", intentosRealizados);
        m.put("desdeCacheIdempotente", desdeCacheIdempotente);
        return m;
    }
}
