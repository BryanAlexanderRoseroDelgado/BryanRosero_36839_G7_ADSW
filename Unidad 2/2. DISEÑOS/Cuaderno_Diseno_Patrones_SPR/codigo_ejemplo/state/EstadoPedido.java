package state;

/**
 * Interfaz State del patrón de diseño State.
 * Define todas las transiciones posibles sobre un Pedido (RF-034, RF-035, RF-037).
 */
public interface EstadoPedido {
    void preparar(Pedido pedido);
    void despachar(Pedido pedido);
    void entregar(Pedido pedido);
    void cancelar(Pedido pedido);
    String nombreEstado();
}
