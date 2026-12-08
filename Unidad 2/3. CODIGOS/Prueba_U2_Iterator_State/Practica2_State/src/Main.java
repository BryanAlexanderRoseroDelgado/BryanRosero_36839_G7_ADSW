import cliente.ClienteConsola;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        new ClienteConsola(new Scanner(System.in)).ejecutar();
    }
}

