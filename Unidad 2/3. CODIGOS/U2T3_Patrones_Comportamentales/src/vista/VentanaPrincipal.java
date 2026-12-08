package vista;

import modelo.mediator.CentralAcademicaMediator;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Dimension;

/**
 * Ventana principal Swing que aloja PanelEstudiantes.
 */
public class VentanaPrincipal extends JFrame {

    public VentanaPrincipal(CentralAcademicaMediator mediador) {
        super("CRUD Estudiantes - Iterator, Mediator y State");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 620));
        setContentPane(new PanelEstudiantes(mediador));
        pack();
        setLocationRelativeTo(null);
    }

    public static void iniciar(CentralAcademicaMediator mediador) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal(mediador).setVisible(true));
    }
}

