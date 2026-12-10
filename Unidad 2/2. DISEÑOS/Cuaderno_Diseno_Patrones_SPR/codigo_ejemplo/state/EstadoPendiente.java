package state;

/**
 * Estado inicial "pendiente": solo permite pasar a "en preparacion"
 * o cancelar el pedido liberando stock reservado y solicitando reembolso (RF-034, RF-037).
 */
public class EstadoPendiente implements EstadoPedido {

    @Override
    public void preparar(Pedido pedido) {
        pedido.cambiarEstado(new EstadoEnPreparacion());
    }

    @Override
    public void despachar(Pedido pedido) {
        throw new IllegalStateException("Transición inválida: no se puede despachar desde pendiente.");
    }

    @Override
    public void entregar(Pedido pedido) {
        throw new IllegalStateException("Transición inválida: no se puede entregar desde pendiente.");
    }

    @Override
    public void cancelar(Pedido pedido) {
        pedido.marcarStockLiberado();
        if (pedido.isPagoAsociado()) {
            pedido.marcarReembolsoSolicitado();
        }
        pedido.cambiarEstado(new EstadoCancelado());
    }

    @Override
    public String nombreEstado() { return "pendiente"; }
}
