package patrones.state;

/**
 * Interfaz State del patrón State para el ciclo de vida del Pago (RF-038, RF-040).
 */
public interface EstadoPago {
    void confirmar(Pago pago, boolean validadoBancariamente, String referenciaBanco, String marcaTiempo);
    void rechazar(Pago pago, String motivo);
    void expirarPorTiempo(Pago pago);
    void reembolsar(Pago pago);
    String nombreEstado();
}
