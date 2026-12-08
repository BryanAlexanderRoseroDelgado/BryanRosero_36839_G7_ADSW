package comando;

import java.util.ArrayList;
import java.util.List;

/**
 * [Patrón Command - Invoker]
 * Recibe cualquier objeto Comando y lo ejecuta sin conocer qué operación realiza
 * ni cómo funciona el repositorio por dentro. También guarda un historial básico.
 */
public class InvocadorComandos {
    private final List<Comando> historial = new ArrayList<>();

    public void ejecutarComando(Comando comando) {
        // Ejecuta la acción encapsulada y la registra en el historial
        comando.ejecutar();
        historial.add(comando);
    }

    public int getTotalComandosEjecutados() {
        return historial.size();
    }
}