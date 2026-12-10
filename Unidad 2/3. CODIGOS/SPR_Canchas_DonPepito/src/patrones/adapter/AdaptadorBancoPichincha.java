package patrones.adapter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador de producción para Banco Pichincha (RF-040 / RF-040-1).
 * Aplica timeout máximo de 5 s (RNF-013), hasta 2 reintentos e idempotencia.
 */
public class AdaptadorBancoPichincha implements ServicioBancario {
    private static final int TIMEOUT_MS = 5000;
    private static final int MAX_REINTENTOS = 2;

    private final ApiBancoPichinchaSDK sdkBanco;
    private final Map<String, RespuestaBancaria> tokensConfirmados = new ConcurrentHashMap<>();

    public AdaptadorBancoPichincha(ApiBancoPichinchaSDK sdkBanco) {
        this.sdkBanco = sdkBanco;
    }

    @Override
    public synchronized RespuestaBancaria verificarTransferencia(String tokenTransaccion, double monto) {
        String clave = tokenTransaccion == null ? "" : tokenTransaccion.trim().toUpperCase();
        if (tokensConfirmados.containsKey(clave)) {
            return tokensConfirmados.get(clave).comoReusoIdempotente();
        }

        long montoCentavos = Math.round(monto * 100);
        String respuestaCruda = "TIMEOUT";
        int intentos = 0;

        for (int intento = 0; intento <= MAX_REINTENTOS; intento++) {
            intentos++;
            respuestaCruda = sdkBanco.consultarMovimiento(clave, montoCentavos, TIMEOUT_MS);
            if (!"TIMEOUT".equals(respuestaCruda)) {
                break;
            }
        }

        if (respuestaCruda.startsWith("APROBADO|")) {
            String[] partes = respuestaCruda.split("\\|");
            RespuestaBancaria ok = new RespuestaBancaria(
                true, partes[1], "confirmado",
                "Transferencia verificada por Banco Pichincha.", intentos, false
            );
            tokensConfirmados.put(clave, ok);
            return ok;
        }

        String motivo = "TIMEOUT".equals(respuestaCruda)
            ? "Sin respuesta bancaria tras 1 intento + 2 reintentos (límite 5 s por intento)."
            : "Banco rechazó la operación: " + respuestaCruda;
        return new RespuestaBancaria(false, "", "rechazado", motivo, intentos, false);
    }

    @Override
    public String nombreProveedor() { return "Banco Pichincha (Adaptador Producción)"; }
}
