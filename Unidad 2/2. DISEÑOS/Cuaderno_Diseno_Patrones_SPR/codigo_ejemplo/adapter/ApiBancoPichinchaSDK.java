package adapter;

/**
 * Simula el SDK externo de Banca Móvil (Adaptee), cuyo contrato usa
 * idempotencyKey, centavos y timeout en milisegundos (RF-040).
 */
public class ApiBancoPichinchaSDK {

    public String consultarMovimiento(String idempotencyKey, long montoCentavos, int timeoutMs) {
        if (timeoutMs > 5000) {
            return "ERR_TIMEOUT_SUPERA_LIMITE";
        }
        if (idempotencyKey == null || idempotencyKey.isBlank() || montoCentavos <= 0) {
            return "ERR_400|PARAMETROS_INVALIDOS";
        }
        if (idempotencyKey.startsWith("TIMEOUT")) {
            return "TIMEOUT";
        }
        if (idempotencyKey.startsWith("RECH")) {
            return "RECHAZADO|FONDOS_INSUFICIENTES";
        }
        return "APROBADO|BP-" + idempotencyKey + "|" + montoCentavos;
    }
}
