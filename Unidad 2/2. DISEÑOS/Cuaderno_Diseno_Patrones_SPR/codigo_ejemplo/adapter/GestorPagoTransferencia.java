package adapter;

/**
 * Cliente (Client) del patrón Adapter: valida transferencias usando
 * exclusivamente ServicioBancario, sin acoplarse al proveedor externo (RF-040).
 */
public class GestorPagoTransferencia {
    private final ServicioBancario servicioBancario;

    public GestorPagoTransferencia(ServicioBancario servicioBancario) {
        this.servicioBancario = servicioBancario;
    }

    public RespuestaBancaria validarTransferencia(String tokenTransaccion, double monto) {
        return servicioBancario.verificarTransferencia(tokenTransaccion, monto);
    }
}
