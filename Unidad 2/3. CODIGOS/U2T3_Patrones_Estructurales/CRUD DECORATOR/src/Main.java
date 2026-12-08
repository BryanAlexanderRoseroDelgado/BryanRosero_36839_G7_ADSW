import componente.EstudianteRepositorio;
import componente.IEstudianteServicio;
import decorator.CalculoNotasDecorador;
import decorator.ValidacionDecorador;
import vista.PantallaPrincipal;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // 1. Componente base (Persistencia pura en TXT)
            IEstudianteServicio repositorioBase = new EstudianteRepositorio();

            // 2. Decorador interno: Calcula promedio y estado (APROBADO / REPROBADO)
            IEstudianteServicio conCalculo = new CalculoNotasDecorador(repositorioBase);

            // 3. Decorador externo: Valida vacíos, rango [0..20] y formato de hasta 2 decimales
            IEstudianteServicio servicioCompleto = new ValidacionDecorador(conCalculo);

            // 4. Se entrega el servicio decorado a la interfaz gráfica
            PantallaPrincipal vista = new PantallaPrincipal(servicioCompleto);
            vista.setVisible(true);
        });
    }
}