package adapter;

/**
 * Interfaz objetivo (Target) del patrón Adapter para validar transferencias
 * mediante la plataforma de banca móvil según RF-040 del Backlog.
 */
public interface ServicioBancario {
    RespuestaBancaria verificarTransferencia(String tokenTransaccion, double monto);
}
