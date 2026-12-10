package patrones.state;

/**
 * Estado terminal "rechazado" (RF-038, RF-040): no admite nuevas transiciones.
 */
public class EstadoPagoRechazado implements EstadoPago {

    @Override
    public void confirmar(Pago pago, boolean validadoBancariamente, String referenciaBanco, String marcaTiempo) {
        throw new IllegalStateException("Pago rechazado: no puede confirmarse.");
    }

    @Override
    public void rechazar(Pago pago, String motivo) {
        throw new IllegalStateException("El pago ya fue rechazado.");
    }

    @Override
    public void expirarPorTiempo(Pago pago) {
        throw new IllegalStateException("El pago ya está en estado terminal rechazado.");
    }

    @Override
    public void reembolsar(Pago pago) {
        throw new IllegalStateException("No procede reembolso sobre un pago rechazado.");
    }

    @Override
    public String nombreEstado() { return "rechazado"; }
}
