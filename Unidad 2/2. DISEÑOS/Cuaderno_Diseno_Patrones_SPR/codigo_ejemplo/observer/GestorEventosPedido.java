package observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Sujeto / Publicador (Subject) del patrón Observer.
 * Administra suscriptores y propaga el evento de nuevo pedido (RF-032, RNF-011, RF-011).
 */
public class GestorEventosPedido {
    private final List<ObservadorPedido> observadores = new ArrayList<>();

    public void suscribir(ObservadorPedido observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void desuscribir(ObservadorPedido observador) {
        observadores.remove(observador);
    }

    public void notificarNuevoPedido(Pedido pedido) {
        for (ObservadorPedido observador : observadores) {
            observador.actualizar(pedido);
        }
    }
}
