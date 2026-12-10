package patrones.adapter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador Sandbox para pruebas previas de RF-040 y RNF-009.
 */
public class AdaptadorSandbox implements ServicioBancario {
    private final Map<String, RespuestaBancaria> tokensConfirmados = new ConcurrentHashMap<>();

    @Override
    public synchronized RespuestaBancaria verificarTransferencia(String tokenTransaccion, double monto) {
        String clave = tokenTransaccion == null ? "" : tokenTransaccion.trim().toUpperCase();
        if (clave.isBlank() || monto <= 0) {
            return new RespuestaBancaria(false, "", "rechazado", "Token o monto inválido en sandbox.", 1, false);
        }
        if (tokensConfirmados.containsKey(clave)) {
            return tokensConfirmados.get(clave).comoReusoIdempotente();
        }
        if (clave.startsWith("TIMEOUT")) {
            return new RespuestaBancaria(false, "", "rechazado",
                "Simulación sandbox: timeout tras 2 reintentos (5 s).", 3, false);
        }
        if (clave.startsWith("ERR") || clave.startsWith("RECH")) {
            return new RespuestaBancaria(false, "", "rechazado",
                "Simulación sandbox: transferencia rechazada.", 1, false);
        }
        RespuestaBancaria ok = new RespuestaBancaria(
            true, "SBX-" + clave, "confirmado",
            "Transferencia validada en ambiente Sandbox (RNF-009).", 1, false
        );
        tokensConfirmados.put(clave, ok);
        return ok;
    }

    @Override
    public String nombreProveedor() { return "Sandbox Bancario (RNF-009)"; }
}
