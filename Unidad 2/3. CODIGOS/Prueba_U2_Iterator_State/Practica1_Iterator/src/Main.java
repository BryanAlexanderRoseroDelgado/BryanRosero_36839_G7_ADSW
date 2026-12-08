import cliente.ClienteConsola;
import patron.ColeccionEstudiantes;
import patron.RegistroEstudiantes;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ColeccionEstudiantes coleccion = new RegistroEstudiantes();
        ClienteConsola cliente = new ClienteConsola(coleccion, new Scanner(System.in));
        cliente.ejecutar();
    }
}

