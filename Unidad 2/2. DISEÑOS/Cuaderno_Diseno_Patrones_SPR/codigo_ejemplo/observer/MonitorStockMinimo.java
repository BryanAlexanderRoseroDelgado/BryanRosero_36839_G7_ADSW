package observer;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Observador concreto 2: verifica tras un pedido si algún producto
 * alcanzó su stock mínimo para activar alerta administrativa (RF-011).
 */
public class MonitorStockMinimo implements ObservadorPedido {
    private final Set<String> productosEnAlerta = new HashSet<>();

    @Override
    public void actualizar(Pedido pedido) {
        for (ItemPedido item : pedido.getItems()) {
            Producto producto = item.getProducto();
            if (verificarUmbral(producto)) {
                productosEnAlerta.add(producto.getCodigo());
                System.out.println("[ALERTA STOCK MINIMO] " + producto.getNombre()
                    + " (actual=" + producto.getStockActual()
                    + ", minimo=" + producto.getStockMinimo() + ")");
            } else {
                productosEnAlerta.remove(producto.getCodigo());
            }
        }
    }

    public boolean verificarUmbral(Producto producto) {
        return producto.bajoStockMinimo();
    }

    public Set<String> getProductosEnAlerta() {
        return Collections.unmodifiableSet(productosEnAlerta);
    }
}
