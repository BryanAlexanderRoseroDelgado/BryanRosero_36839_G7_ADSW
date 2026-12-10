package adapter;

import java.util.HashMap;
import java.util.Map;

/**
 * Adaptador concreto para Banco Pichincha (Adapter).
 * Traduce el contrato externo y aplica timeout de 5 s, hasta 2 reintentos
 * e idempotencia por tokenTransaccion (RF-040, RNF-009, RNF-013, RNF-020).
 */
public class AdaptadorBancoPichincha implements ServicioBancario {
    private static final int TIMEOUT_MS = 5000;
    private static final int MAX_REINTENTOS = 2;

    private final ApiBancoPichinchaSDK sdkBanco;
    private final Map<String, RespuestaBancaria> tokensConfirmados = new HashMap<>();

    public AdaptadorBancoPichincha(ApiBancoPichinchaSDK sdkBanco) {
        this.sdkBanco = sdkBanco;
    }

    @Override
    public RespuestaBancaria verificarTransferencia(String tokenTransaccion, double monto) {
        // Control de idempotencia (RF-040): no duplicar si la confirmación ya fue validada
        if (tokensConfirmados.containsKey(tokenTransaccion)) {
            return tokensConfirmados.get(tokenTransaccion);
        }

        long montoCentavos = Math.round(monto * 100);
        String respuestaCruda = "TIMEOUT";

        // Hasta 1 intento inicial + 2 reintentos automáticos con timeout <= 5 s (RF-040, RNF-013)
        for (int intento = 0; intento <= MAX_REINTENTOS; intento++) {
            respuestaCruda = sdkBanco.consultarMovimiento(tokenTransaccion, montoCentavos, TIMEOUT_MS);
            if (!"TIMEOUT".equals(respuestaCruda)) {
                break;
            }
        }

        if (respuestaCruda.startsWith("APROBADO|")) {
            String[] partes = respuestaCruda.split("\\|");
            RespuestaBancaria ok = new RespuestaBancaria(
                true, partes[1], "confirmado", "Transferencia verificada con éxito."
            );
            tokensConfirmados.put(tokenTransaccion, ok);
            return ok;
        }

        String motivo = "TIMEOUT".equals(respuestaCruda)
            ? "Sin respuesta bancaria tras agotar los reintentos (timeout 5 s)."
            : respuestaCruda;
        return new RespuestaBancaria(false, "", "rechazado", motivo);
    }

    @Override
    public RespuestaBancaria solicitarReembolso(String tokenTransaccion, double monto, String motivo) {
        long montoCentavos = Math.round(monto * 100);
        String respuestaCruda = sdkBanco.reversarOperacion(tokenTransaccion, montoCentavos, motivo);

        if (respuestaCruda.startsWith("REEMBOLSADO|")) {
            String[] partes = respuestaCruda.split("\\|");
            return new RespuestaBancaria(
                true, partes[1], "reembolsado", "Devolución procesada por banca móvil."
            );
        }
        return new RespuestaBancaria(false, "", "rechazado", respuestaCruda);
    }
}
