package state;

import java.time.LocalDateTime;

/**
 * Estado "en preparacion": solo permite pasar a "despachado" registrando la hora (RF-035).
 * Rechaza cancelar por regla estricta de RF-037 para cliente.
 */
public class EstadoEnPreparacion implements EstadoPedido {

    @Override
    public void preparar(Pedido pedido) {
        throw new IllegalStateException("El pedido ya se encuentra en preparación.");
    }

    @Override
    public void despachar(Pedido pedido) {
        pedido.registrarHoraDespacho(LocalDateTime.now().toString());
        pedido.cambiarEstado(new EstadoDespachado());
    }

    @Override
    public void entregar(Pedido pedido) {
        throw new IllegalStateException("Transición inválida: debe despacharse antes de entregar.");
    }

    @Override
    public void cancelar(Pedido pedido) {
        throw new IllegalStateException(
            "No permitido: un pedido en preparación ya no puede cancelarse (RF-037)."
        );
    }

    @Override
    public String nombreEstado() { return "en preparacion"; }
}
