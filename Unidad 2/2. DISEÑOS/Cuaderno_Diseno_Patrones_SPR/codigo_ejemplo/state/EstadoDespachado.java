package state;

/**
 * Estado "despachado": solo permite avanzar a "entregado".
 * Rechaza cancelación o retroceso (RF-034).
 */
public class EstadoDespachado implements EstadoPedido {

    @Override
    public void preparar(Pedido pedido) {
        throw new IllegalStateException("Transición inválida: el pedido ya fue despachado.");
    }

    @Override
    public void despachar(Pedido pedido) {
        throw new IllegalStateException("El pedido ya fue despachado.");
    }

    @Override
    public void entregar(Pedido pedido) {
        pedido.cambiarEstado(new EstadoEntregado());
    }

    @Override
    public void cancelar(Pedido pedido) {
        throw new IllegalStateException("Prohibido cancelar un pedido ya despachado (RF-034).");
    }

    @Override
    public String nombreEstado() { return "despachado"; }
}
