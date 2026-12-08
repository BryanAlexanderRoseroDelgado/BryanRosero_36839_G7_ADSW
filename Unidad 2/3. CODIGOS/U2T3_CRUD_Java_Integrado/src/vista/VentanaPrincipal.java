package vista;

import controlador.EstudianteController;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Dimension;

/**
 * Ventana principal Swing que aloja PanelAcademico.
 */
public class VentanaPrincipal extends JFrame {

    public VentanaPrincipal(EstudianteController controlador) {
        super("CRUD Estudiantes - Calificaciones Parciales (Java + 6 Patrones GoF)");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1140, 740));
        setContentPane(new PanelAcademico(controlador));
        pack();
        setLocationRelativeTo(null);
    }

    public static void iniciar(EstudianteController controlador) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal(controlador).setVisible(true));
    }
}
