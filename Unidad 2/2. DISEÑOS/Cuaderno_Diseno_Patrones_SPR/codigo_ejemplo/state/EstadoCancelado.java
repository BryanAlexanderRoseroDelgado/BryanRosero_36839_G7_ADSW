package state;

/**
 * Estado terminal "cancelado": rechaza el 100% de transiciones posteriores (RF-034).
 */
public class EstadoCancelado implements EstadoPedido {

    @Override
    public void preparar(Pedido pedido) {
        throw new IllegalStateException("Pedido cancelado: no puede pasar a preparación.");
    }

    @Override
    public void despachar(Pedido pedido) {
        throw new IllegalStateException("Pedido cancelado: no puede despacharse.");
    }

    @Override
    public void entregar(Pedido pedido) {
        throw new IllegalStateException("Pedido cancelado: no puede entregarse.");
    }

    @Override
    public void cancelar(Pedido pedido) {
        throw new IllegalStateException("El pedido ya se encuentra cancelado.");
    }

    @Override
    public String nombreEstado() { return "cancelado"; }
}
