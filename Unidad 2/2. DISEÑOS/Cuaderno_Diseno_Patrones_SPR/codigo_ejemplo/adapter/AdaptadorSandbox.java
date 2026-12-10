package adapter;

import java.util.HashMap;
import java.util.Map;

/**
 * Adaptador Sandbox para pruebas previas de RF-040 y RNF-009.
 */
public class AdaptadorSandbox implements ServicioBancario {
    private final Map<String, RespuestaBancaria> tokensConfirmados = new HashMap<>();

    @Override
    public RespuestaBancaria verificarTransferencia(String tokenTransaccion, double monto) {
        if (tokensConfirmados.containsKey(tokenTransaccion)) {
            return tokensConfirmados.get(tokenTransaccion);
        }
        if (tokenTransaccion == null || tokenTransaccion.startsWith("ERR") || monto <= 0) {
            return new RespuestaBancaria(false, "", "rechazado", "Rechazo simulado en sandbox.");
        }
        RespuestaBancaria ok = new RespuestaBancaria(
            true, "SBX-" + tokenTransaccion, "confirmado", "Confirmación válida en sandbox."
        );
        tokensConfirmados.put(tokenTransaccion, ok);
        return ok;
    }
}
