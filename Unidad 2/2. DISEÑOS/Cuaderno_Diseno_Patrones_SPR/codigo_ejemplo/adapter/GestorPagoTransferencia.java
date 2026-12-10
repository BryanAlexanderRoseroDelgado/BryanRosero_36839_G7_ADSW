package adapter;

/**
 * Cliente (Client) del patrón Adapter: opera únicamente con ServicioBancario,
 * sin acoplarse al SDK real de Banco Pichincha ni al ambiente sandbox.
 */
public class GestorPagoTransferencia {
    private final ServicioBancario servicioBancario;

    public GestorPagoTransferencia(ServicioBancario servicioBancario) {
        this.servicioBancario = servicioBancario;
    }

    public RespuestaBancaria procesarPago(String tokenTransaccion, double monto) {
        return servicioBancario.verificarTransferencia(tokenTransaccion, monto);
    }

    public RespuestaBancaria procesarDevolucion(String tokenTransaccion, double monto, String motivo) {
        return servicioBancario.solicitarReembolso(tokenTransaccion, monto, motivo);
    }
}
