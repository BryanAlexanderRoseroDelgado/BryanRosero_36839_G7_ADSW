package cliente;

import modelo.Estudiante;
import patron.ColeccionEstudiantes;
import patron.IteradorEstudiante;
import java.util.Locale;
import java.util.Scanner;

public class ClienteConsola {
    private ColeccionEstudiantes coleccion;
    private Scanner sc;

    public ClienteConsola(ColeccionEstudiantes coleccion, Scanner sc) {
        this.coleccion = coleccion;
        this.sc = sc;
    }

    public void ejecutar() {
        String seguir = "s";
        while (seguir.equalsIgnoreCase("s")) {
            try {
                System.out.print("ID: "); String id = sc.nextLine();
                System.out.print("Apellidos: "); String ape = sc.nextLine();
                System.out.print("Nombres: "); String nom = sc.nextLine();
                System.out.print("Email: "); String email = sc.nextLine();
                System.out.print("Nota P1: "); double p1 = Double.parseDouble(sc.nextLine());
                System.out.print("Nota P2: "); double p2 = Double.parseDouble(sc.nextLine());
                System.out.print("Nota P3: "); double p3 = Double.parseDouble(sc.nextLine());

                Estudiante e = new Estudiante(id, ape, nom, email, p1, p2, p3);
                coleccion.registrar(e);
                System.out.printf(Locale.US, "Promedio: %.2f | Resultado: %s%n",
                    e.calcularPromedio(), e.estaAprobado() ? "Aprobado" : "No aprobado");
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
            System.out.print("Otro estudiante? (s/n): ");
            if (!sc.hasNextLine()) break;
            seguir = sc.nextLine().trim();
        }

        System.out.println("\n--- TODOS LOS ESTUDIANTES ---");
        IteradorEstudiante itTodos = coleccion.crearIterador();
        while (itTodos.haySiguiente()) {
            Estudiante e = itTodos.siguiente();
            System.out.printf(Locale.US, "%s | %s %s | %.2f | %s%n",
                e.getId(), e.getNombres(), e.getApellidos(),
                e.calcularPromedio(), e.estaAprobado() ? "Aprobado" : "No aprobado");
        }

        System.out.println("\n--- REPORTE REPROBADOS ---");
        IteradorEstudiante itRep = coleccion.crearIteradorReprobados();
        while (itRep.haySiguiente()) {
            Estudiante e = itRep.siguiente();
            System.out.printf(Locale.US, "%s | %s | %.2f | No aprobado%n",
                e.getId(), e.getNombres(), e.calcularPromedio());
        }
    }
}
