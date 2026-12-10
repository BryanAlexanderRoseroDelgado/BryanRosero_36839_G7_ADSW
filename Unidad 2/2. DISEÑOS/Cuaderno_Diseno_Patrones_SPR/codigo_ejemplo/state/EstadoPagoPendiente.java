package state;

/**
 * Estado inicial "pendiente" (RF-038):
 * - Exige validación bancaria si el método es transferencia (RF-040).
 * - Si expira a los 15 min, pasa a rechazado y libera el pedido (RF-030) o reserva (RF-022).
 */
public class EstadoPagoPendiente implements EstadoPago {

    @Override
    public void confirmar(Pago pago, boolean validadoBancariamente, String referenciaBanco) {
        if ("TRANSFERENCIA".equalsIgnoreCase(pago.getMetodoPago()) && !validadoBancariamente) {
            throw new IllegalStateException(
                "RF-040: nunca marcar 'confirmado' sin validación de banca móvil."
            );
        }
        pago.registrarReferenciaBanco(referenciaBanco);
        pago.cambiarEstado(new EstadoPagoConfirmado());
    }

    @Override
    public void rechazar(Pago pago, String motivo) {
        pago.liberarRecursoAsociado();
        pago.cambiarEstado(new EstadoPagoRechazado());
    }

    @Override
    public void expirarPorTiempo(Pago pago) {
        // Regla RF-038: expira en máximo 15 min y libera el pedido o reserva asociada
        pago.liberarRecursoAsociado();
        pago.cambiarEstado(new EstadoPagoRechazado());
    }

    @Override
    public void reembolsar(Pago pago) {
        throw new IllegalStateException("No se puede reembolsar un pago pendiente sin confirmar.");
    }

    @Override
    public String nombreEstado() { return "pendiente"; }
}
