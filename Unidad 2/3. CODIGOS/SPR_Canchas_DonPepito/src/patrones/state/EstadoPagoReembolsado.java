package patrones.state;

/**
 * Estado terminal "reembolsado" (RF-038): no admite nuevas transiciones.
 */
public class EstadoPagoReembolsado implements EstadoPago {

    @Override
    public void confirmar(Pago pago, boolean validadoBancariamente, String referenciaBanco, String marcaTiempo) {
        throw new IllegalStateException("Pago reembolsado: estado terminal.");
    }

    @Override
    public void rechazar(Pago pago, String motivo) {
        throw new IllegalStateException("Pago reembolsado: estado terminal.");
    }

    @Override
    public void expirarPorTiempo(Pago pago) {
        throw new IllegalStateException("Pago reembolsado: estado terminal.");
    }

    @Override
    public void reembolsar(Pago pago) {
        throw new IllegalStateException("El pago ya fue reembolsado.");
    }

    @Override
    public String nombreEstado() { return "reembolsado"; }
}
