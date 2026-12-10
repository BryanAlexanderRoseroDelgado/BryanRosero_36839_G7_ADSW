package observer;

/**
 * Interfaz Suscriptor (Observer) que reaccionará ante eventos de nuevos pedidos.
 */
public interface ObservadorPedido {
    void actualizar(Pedido pedido);
}
