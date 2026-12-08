import servicio.EstudianteServicio;
import vista.PantallaPrincipal;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            EstudianteServicio servicio = new EstudianteServicio();
            PantallaPrincipal vista = new PantallaPrincipal(servicio);
            vista.setVisible(true);
        });
    }
}