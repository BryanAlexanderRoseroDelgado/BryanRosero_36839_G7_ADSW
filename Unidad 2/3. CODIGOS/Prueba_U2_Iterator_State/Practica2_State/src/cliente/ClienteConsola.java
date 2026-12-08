package cliente;

import modelo.Estudiante;
import patron.EstadoNoAprobado;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class ClienteConsola {
    private List<Estudiante> lista = new ArrayList<>();
    private Scanner sc;

    public ClienteConsola(Scanner sc) {
        this.sc = sc;
    }

    private Estudiante buscar(String id) {
        for (Estudiante e : lista) {
            if (e.getId().equalsIgnoreCase(id.trim())) return e;
        }
        return null;
    }

    public void ejecutar() {
        String op = "";
        while (!op.equals("0")) {
            System.out.println("\n1. Ingresar estudiante  2. Actualizar notas  0. Salir");
            System.out.print("Opcion: ");
            if (!sc.hasNextLine()) break;
            op = sc.nextLine().trim();

            if (op.equals("1")) {
                String seguir = "s";
                while (seguir.equalsIgnoreCase("s")) {
                    try {
                        System.out.print("ID: "); String id = sc.nextLine();
                        if (buscar(id) != null) throw new IllegalArgumentException("ID repetido.");
                        System.out.print("Apellidos: "); String ape = sc.nextLine();
                        System.out.print("Nombres: "); String nom = sc.nextLine();
                        System.out.print("Email: "); String email = sc.nextLine();
                        Estudiante e = new Estudiante(id, ape, nom, email, new EstadoNoAprobado());

                        System.out.print("Nota P1: "); double p1 = Double.parseDouble(sc.nextLine());
                        System.out.print("Nota P2: "); double p2 = Double.parseDouble(sc.nextLine());
                        System.out.print("Nota P3: "); double p3 = Double.parseDouble(sc.nextLine());
                        e.registrarNota(p1, p2, p3);
                        lista.add(e);

                        System.out.printf(Locale.US, "Promedio: %.2f | Resultado: %s (%s)%n",
                            e.calcularPromedio(), e.obtenerResultado(), e.getEstado().getClass().getSimpleName());
                    } catch (Exception ex) {
                        System.out.println("Error: " + ex.getMessage());
                    }
                    System.out.print("Otro estudiante? (s/n): ");
                    if (!sc.hasNextLine()) break;
                    seguir = sc.nextLine().trim();
                }
            } else if (op.equals("2")) {
                try {
                    System.out.print("ID del estudiante: ");
                    Estudiante e = buscar(sc.nextLine());
                    if (e == null) {
                        System.out.println("No encontrado.");
                        continue;
                    }
                    String antes = e.getEstado().getClass().getSimpleName();
                    System.out.print("Nueva P1: "); double p1 = Double.parseDouble(sc.nextLine());
                    System.out.print("Nueva P2: "); double p2 = Double.parseDouble(sc.nextLine());
                    System.out.print("Nueva P3: "); double p3 = Double.parseDouble(sc.nextLine());
                    e.registrarNota(p1, p2, p3);
                    System.out.printf(Locale.US, "Promedio: %.2f | Resultado: %s (%s -> %s)%n",
                        e.calcularPromedio(), e.obtenerResultado(), antes, e.getEstado().getClass().getSimpleName());
                } catch (Exception ex) {
                    System.out.println("Error: " + ex.getMessage());
                }
            }
        }
    }
}
