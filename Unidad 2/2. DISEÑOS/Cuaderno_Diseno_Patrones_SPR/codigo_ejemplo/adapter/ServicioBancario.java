package adapter;

/**
 * Interfaz objetivo (Target) que define el contrato limpio que utiliza
 * el sistema SPR + GI para validar transferencias y reembolsos (RF-040, RF-041).
 */
public interface ServicioBancario {
    RespuestaBancaria verificarTransferencia(String tokenTransaccion, double monto);
    RespuestaBancaria solicitarReembolso(String tokenTransaccion, double monto, String motivo);
}
