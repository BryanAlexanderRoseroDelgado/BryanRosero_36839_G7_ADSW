package patrones.adapter;

/**
 * Simulación fiel del SDK externo de Banco Pichincha (Adaptee):
 * recibe monto en centavos y timeout en milisegundos, retornando tramas crudas.
 */
public class ApiBancoPichinchaSDK {

    public String consultarMovimiento(String idempotencyKey, long montoCentavos, int timeoutMs) {
        if (timeoutMs > 5000) return "ERR_TIMEOUT_SUPERA_LIMITE";
        if (idempotencyKey == null || idempotencyKey.isBlank() || montoCentavos <= 0) {
            return "ERR_400|PARAMETROS_INVALIDOS";
        }
        String upper = idempotencyKey.toUpperCase();
        if (upper.startsWith("TIMEOUT")) {
            return "TIMEOUT";
        }
        if (upper.startsWith("RECH")) {
            return "RECHAZADO|FONDOS_INSUFICIENTES";
        }
        return "APROBADO|BP-" + upper + "|" + montoCentavos;
    }
}
