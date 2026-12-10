package observer;

import java.util.List;

/**
 * Observador concreto 1: notifica a todos los vendedores activos
 * el detalle exacto del nuevo pedido, con hasta 3 reintentos (RF-032, RNF-011).
 */
public class NotificadorVendedor implements ObservadorPedido {
    private static final int MAX_REINTENTOS = 3;
    private final List<String> vendedoresActivos;

    public NotificadorVendedor(List<String> vendedoresActivos) {
        this.vendedoresActivos = List.copyOf(vendedoresActivos);
    }

    @Override
    public void actualizar(Pedido pedido) {
        String mensaje = construirDetalleAlerta(pedido);
        for (String vendedor : vendedoresActivos) {
            boolean confirmado = false;
            for (int intento = 1; intento <= MAX_REINTENTOS && !confirmado; intento++) {
                confirmado = enviarConConfirmacion(vendedor, mensaje);
            }
        }
    }

    private String construirDetalleAlerta(Pedido pedido) {
        return "[ALERTA NUEVO PEDIDO <=5s] " + pedido.obtenerDetalleResumen();
    }

    private boolean enviarConConfirmacion(String vendedor, String mensaje) {
        System.out.println("Notificando a " + vendedor + ": " + mensaje);
        return true;
    }
}
