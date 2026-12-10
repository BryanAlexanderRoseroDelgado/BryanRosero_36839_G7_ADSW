package adapter;

import java.util.HashMap;
import java.util.Map;

/**
 * Adaptador Sandbox para pruebas previas a producción (RNF-009):
 * simula confirmación exitosa, rechazo y devolución sin depender del banco real.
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
            true, "SBX-" + tokenTransaccion, "confirmado", "Confirmación exitosa en sandbox."
        );
        tokensConfirmados.put(tokenTransaccion, ok);
        return ok;
    }

    @Override
    public RespuestaBancaria solicitarReembolso(String tokenTransaccion, double monto, String motivo) {
        if (!tokensConfirmados.containsKey(tokenTransaccion)) {
            return new RespuestaBancaria(false, "", "rechazado", "Token no encontrado en sandbox.");
        }
        return new RespuestaBancaria(
            true, "SBX-REV-" + tokenTransaccion, "reembolsado", "Devolución simulada en sandbox."
        );
    }
}
