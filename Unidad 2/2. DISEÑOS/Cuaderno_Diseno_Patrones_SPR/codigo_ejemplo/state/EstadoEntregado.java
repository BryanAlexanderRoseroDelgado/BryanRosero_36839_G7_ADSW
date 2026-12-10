package state;

/**
 * Estado terminal "entregado": rechaza el 100% de transiciones posteriores (RF-034).
 */
public class EstadoEntregado implements EstadoPedido {

    @Override
    public void preparar(Pedido pedido) {
        throw new IllegalStateException("Pedido entregado: no admite cambios de estado.");
    }

    @Override
    public void despachar(Pedido pedido) {
        throw new IllegalStateException("Pedido entregado: no admite cambios de estado.");
    }

    @Override
    public void entregar(Pedido pedido) {
        throw new IllegalStateException("El pedido ya fue entregado.");
    }

    @Override
    public void cancelar(Pedido pedido) {
        throw new IllegalStateException("Prohibido cancelar un pedido ya entregado (RF-034).");
    }

    @Override
    public String nombreEstado() { return "entregado"; }
}
