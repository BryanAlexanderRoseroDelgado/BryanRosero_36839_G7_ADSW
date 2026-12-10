package adapter;

/**
 * Simula el SDK externo del proveedor bancario (Adaptee), cuyo contrato
 * usa centavos, timeout en milisegundos y cadenas crudas incompatibles con SPR.
 */
public class ApiBancoPichinchaSDK {

    public String consultarMovimiento(String idempotencyKey, long montoCentavos, int timeoutMs) {
        if (timeoutMs > 5000) {
            return "ERR_CONFIG_TIMEOUT";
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

    public String reversarOperacion(String idempotencyKey, long montoCentavos, String detalle) {
        if (montoCentavos <= 0 || detalle == null || detalle.isBlank()) {
            return "RECHAZADO|DATOS_REEMBOLSO_INVALIDOS";
        }
        return "REEMBOLSADO|REV-" + idempotencyKey;
    }
}
