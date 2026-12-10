package observer;

import java.util.List;

/**
 * Entidad de dominio Pedido que encapsula los datos requeridos en la alerta (RF-032).
 */
public class Pedido {
    private final String idPedido;
    private final String ubicacionEntrega;
    private final List<ItemPedido> items;

    public Pedido(String idPedido, String ubicacionEntrega, List<ItemPedido> items) {
        this.idPedido = idPedido;
        this.ubicacionEntrega = ubicacionEntrega;
        this.items = List.copyOf(items);
    }

    public String obtenerDetalleResumen() {
        StringBuilder sb = new StringBuilder();
        sb.append("Pedido ").append(idPedido).append(" [Ubicación: ").append(ubicacionEntrega).append("] -> ");
        for (int i = 0; i < items.size(); i++) {
            ItemPedido item = items.get(i);
            sb.append(item.getCantidad()).append("x ").append(item.getProducto().getNombre());
            if (i < items.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    public String getIdPedido() { return idPedido; }
    public List<ItemPedido> getItems() { return items; }
}
