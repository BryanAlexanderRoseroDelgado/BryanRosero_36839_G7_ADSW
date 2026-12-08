import comando.InvocadorComandos;
import receptor.EstudianteRepositorio;
import vista.PantallaPrincipal;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada de la aplicación.
 * Conecta las piezas principales: Receptor (EstudianteRepositorio),
 * Invoker (InvocadorComandos) y Cliente/Vista (PantallaPrincipal).
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Se instancia el Receptor que maneja la persistencia en archivo
            EstudianteRepositorio repositorio = new EstudianteRepositorio();
            // Se instancia el Invocador encargado de ejecutar y registrar los comandos
            InvocadorComandos invocador = new InvocadorComandos();
            // Se pasa el receptor y el invocador a la vista (Cliente)
            PantallaPrincipal vista = new PantallaPrincipal(repositorio, invocador);
            vista.setVisible(true);
        });
    }
}