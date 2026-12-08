import fachada.EstudianteFachada;
import vista.PantallaPrincipal;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            EstudianteFachada fachada = new EstudianteFachada();
            PantallaPrincipal vista = new PantallaPrincipal(fachada);
            vista.setVisible(true);
        });
    }
}