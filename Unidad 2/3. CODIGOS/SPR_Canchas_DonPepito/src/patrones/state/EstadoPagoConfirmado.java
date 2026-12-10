package patrones.state;

/**
 * Estado "confirmado" (RF-038): solo permite transicionar hacia "reembolsado".
 */
public class EstadoPagoConfirmado implements EstadoPago {

    @Override
    public void confirmar(Pago pago, boolean validadoBancariamente, String referenciaBanco, String marcaTiempo) {
        throw new IllegalStateException("El pago ya se encuentra confirmado.");
    }

    @Override
    public void rechazar(Pago pago, String motivo) {
        throw new IllegalStateException("Un pago confirmado no puede pasar a rechazado.");
    }

    @Override
    public void expirarPorTiempo(Pago pago) {
        throw new IllegalStateException("Un pago confirmado no expira por tiempo.");
    }

    @Override
    public void reembolsar(Pago pago) {
        pago.liberarRecursoAsociado();
        pago.registrarMotivo("Pago reembolsado y descontado en ingresos netos (RF-038 / RF-044).");
        pago.cambiarEstado(new EstadoPagoReembolsado());
    }

    @Override
    public String nombreEstado() { return "confirmado"; }
}
