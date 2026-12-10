package patrones.adapter;

/**
 * Target del patrón Adapter para validar transferencias (RF-040).
 */
public interface ServicioBancario {
    RespuestaBancaria verificarTransferencia(String tokenTransaccion, double monto);
    String nombreProveedor();
}
