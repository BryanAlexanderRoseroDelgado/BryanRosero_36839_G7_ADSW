package adapter;

import java.util.HashMap;
import java.util.Map;

/**
 * Adaptador de producción para Banco Pichincha (RF-040 / tarea RF-040-1).
 * Aplica timeout máximo de 5 s (RNF-013), hasta 2 reintentos e idempotencia.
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
        // Idempotencia (RF-040): no duplicar el registro ante confirmaciones repetidas
        if (tokensConfirmados.containsKey(tokenTransaccion)) {
            return tokensConfirmados.get(tokenTransaccion);
        }

        long montoCentavos = Math.round(monto * 100);
        String respuestaCruda = "TIMEOUT";

        // 1 intento inicial + hasta 2 reintentos automáticos con timeout de 5 s
        for (int intento = 0; intento <= MAX_REINTENTOS; intento++) {
            respuestaCruda = sdkBanco.consultarMovimiento(tokenTransaccion, montoCentavos, TIMEOUT_MS);
            if (!"TIMEOUT".equals(respuestaCruda)) {
                break;
            }
        }

        if (respuestaCruda.startsWith("APROBADO|")) {
            String[] partes = respuestaCruda.split("\\|");
            RespuestaBancaria ok = new RespuestaBancaria(
                true, partes[1], "confirmado", "Transferencia validada por banca móvil."
            );
            tokensConfirmados.put(tokenTransaccion, ok);
            return ok;
        }

        String motivo = "TIMEOUT".equals(respuestaCruda)
            ? "Sin respuesta bancaria tras agotar los reintentos (timeout 5 s)."
            : respuestaCruda;
        // Regla RF-040: nunca marcar 'confirmado' sin validación bancaria
        return new RespuestaBancaria(false, "", "rechazado", motivo);
    }
}
