package patrones.state;

import java.time.Instant;

/**
 * Estado inicial "pendiente" (RF-038):
 * - Exige validación bancaria para TRANSFERENCIA (RF-040).
 * - Si expira a los 15 min, pasa a rechazado y libera pedido (RF-030) o reserva (RF-022).
 */
public class EstadoPagoPendiente implements EstadoPago {

    @Override
    public void confirmar(Pago pago, boolean validadoBancariamente, String referenciaBanco, String marcaTiempo) {
        if ("TRANSFERENCIA".equalsIgnoreCase(pago.getMetodoPago()) && !validadoBancariamente) {
            throw new IllegalStateException(
                "RF-040: nunca marcar 'confirmado' sin validación bancaria válida."
            );
        }
        String ref = (referenciaBanco == null || referenciaBanco.isBlank())
            ? ("EF-" + pago.getIdPago())
            : referenciaBanco;
        String ts = (marcaTiempo == null || marcaTiempo.isBlank())
            ? Instant.now().toString()
            : marcaTiempo;
        pago.registrarComprobante(ref, ts);
        pago.registrarMotivo("Pago confirmado correctamente.");
        pago.cambiarEstado(new EstadoPagoConfirmado());
    }

    @Override
    public void rechazar(Pago pago, String motivo) {
        pago.liberarRecursoAsociado();
        pago.registrarMotivo(motivo);
        pago.cambiarEstado(new EstadoPagoRechazado());
    }

    @Override
    public void expirarPorTiempo(Pago pago) {
        pago.liberarRecursoAsociado();
        pago.registrarMotivo("Expiró el plazo de 15 minutos (RF-038): recurso liberado.");
        pago.cambiarEstado(new EstadoPagoRechazado());
    }

    @Override
    public void reembolsar(Pago pago) {
        throw new IllegalStateException("No se puede reembolsar un pago pendiente sin confirmar.");
    }

    @Override
    public String nombreEstado() { return "pendiente"; }
}
