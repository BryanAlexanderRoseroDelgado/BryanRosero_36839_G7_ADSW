package adapter;

import java.time.Instant;

/**
 * Objeto de respuesta normalizado para el dominio del SPR + GI.
 * Conserva referencia bancaria y marca de tiempo no editable (RNF-020).
 */
public class RespuestaBancaria {
    private final boolean confirmado;
    private final String referenciaBanco;
    private final String codigoEstado;
    private final String mensaje;
    private final String marcaTiempo;

    public RespuestaBancaria(boolean confirmado, String referenciaBanco,
                             String codigoEstado, String mensaje) {
        this.confirmado = confirmado;
        this.referenciaBanco = referenciaBanco;
        this.codigoEstado = codigoEstado;
        this.mensaje = mensaje;
        this.marcaTiempo = Instant.now().toString();
    }

    public boolean isConfirmado() { return confirmado; }
    public String getReferenciaBanco() { return referenciaBanco; }
    public String getCodigoEstado() { return codigoEstado; }
    public String getMensaje() { return mensaje; }
    public String getMarcaTiempo() { return marcaTiempo; }
}
