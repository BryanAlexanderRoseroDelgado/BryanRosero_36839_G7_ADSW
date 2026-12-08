package vista;

import modelo.Estudiante;
import modelo.iterator.IteradorEstudiantes;
import modelo.mediator.CentralAcademicaMediator;
import modelo.reportes.GeneradorReporteFacade;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Vista de consola interactiva (opcional con --consola).
 */
public class ConsolaView {
    private final CentralAcademicaMediator mediador;
    private final Scanner scanner = new Scanner(System.in);

    public ConsolaView(CentralAcademicaMediator mediador) {
        this.mediador = mediador;
    }

    private int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (!scanner.hasNextLine()) {
                return 0;
            }
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero entero valido.");
            }
        }
    }

    private String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("No hay mas datos de entrada.");
            }
            String linea = scanner.nextLine().trim();
            if (!linea.isEmpty()) {
                return linea;
            }
            System.out.println("Este campo es obligatorio.");
        }
    }

    private double leerNota(String mensaje) {
        while (true) {
            String txt = leerTexto(mensaje).replace(',', '.');
            try {
                double nota = Double.parseDouble(txt);
                if (nota >= 0.0 && nota <= 20.0) {
                    return nota;
                }
                System.out.println("La nota debe estar entre 0.00 y 20.00.");
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero decimal valido.");
            }
        }
    }

    private void registrar() {
        try {
            Estudiante est = mediador.registrarEstudiante(
                leerTexto("ID (L00XXXXXX): "),
                leerTexto("Apellidos: "),
                leerTexto("Nombres: "),
                leerTexto("Email: "),
                leerNota("Nota P1 (0-20): "),
                leerNota("Nota P2 (0-20): "),
                leerNota("Nota P3 (0-20): ")
            );
            System.out.println("Registrado correctamente:");
            mostrar(est);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void consultar() {
        try {
            System.out.println("\n1. Buscar por ID | 2. Todos | 3. APROBADOS | 4. NO APROBADOS | 5. Ranking");
            int sub = leerEntero("Consulta: ");
            switch (sub) {
                case 1 -> mostrar(mediador.buscarPorId(leerTexto("ID: ")));
                case 2 -> listar(mediador.crearIterador("TODOS"));
                case 3 -> listar(mediador.crearIterador("APROBADO"));
                case 4 -> listar(mediador.crearIterador("NO APROBADO"));
                case 5 -> listar(mediador.crearIterador("RANKING"));
                default -> System.out.println("Opcion no valida.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void listar(IteradorEstudiantes it) {
        int n = 0;
        while (it.tieneSiguiente()) {
            n++;
            System.out.println("--- #" + n + " ---");
            mostrar(it.siguiente());
        }
        if (n == 0) {
            System.out.println("Sin registros para este criterio.");
        }
    }

    private void modificar() {
        try {
            Estudiante est = mediador.modificarEstudiante(
                leerTexto("ID (L00XXXXXX): "),
                leerTexto("Apellidos: "),
                leerTexto("Nombres: "),
                leerTexto("Email: "),
                leerNota("Nota P1 (0-20): "),
                leerNota("Nota P2 (0-20): "),
                leerNota("Nota P3 (0-20): ")
            );
            System.out.println("Modificado correctamente:");
            mostrar(est);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void eliminar() {
        try {
            mediador.eliminarEstudiante(leerTexto("ID a eliminar: "));
            System.out.println("Estudiante eliminado.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void verBitacora() {
        List<String> eventos = mediador.obtenerBitacora();
        if (eventos.isEmpty()) {
            System.out.println("Sin eventos registrados.");
            return;
        }
        eventos.forEach(System.out::println);
    }

    private void generarReporteConsola() {
        System.out.println("\nCriterio (TODOS / APROBADO / NO APROBADO / RANKING): ");
        String criterio = leerTexto("Criterio: ").toUpperCase(Locale.ROOT);
        GeneradorReporteFacade facade = new GeneradorReporteFacade(mediador);
        System.out.println("\n" + facade.generarReporte(criterio, true, true));
    }

    private void mostrar(Estudiante e) {
        System.out.printf(
            Locale.US,
            "ID: %s | %s %s | %s%n  P1: %.2f | P2: %.2f | P3: %.2f | Promedio: %.2f | Resultado: %s%n  %s%n",
            e.getId(), e.getApellidos(), e.getNombres(), e.getEmail(),
            e.getNotaP1(), e.getNotaP2(), e.getNotaP3(), e.getPromedio(), e.getResultado(),
            e.getDetalleEstado()
        );
    }

    public void ejecutar() {
        int opcion;
        do {
            System.out.println("\n=== CRUD ESTUDIANTES (ITERATOR, MEDIATOR, STATE) ===");
            System.out.println("1. Registrar estudiante");
            System.out.println("2. Consultar estudiantes (Iterator)");
            System.out.println("3. Modificar estudiante");
            System.out.println("4. Eliminar estudiante");
            System.out.println("5. Ver bitacora de eventos (Mediator)");
            System.out.println("6. Generar reporte de estudiantes (Facade + Iterator + Decorator)");
            System.out.println("0. Salir");
            opcion = leerEntero("Opcion: ");
            switch (opcion) {
                case 1 -> registrar();
                case 2 -> consultar();
                case 3 -> modificar();
                case 4 -> eliminar();
                case 5 -> verBitacora();
                case 6 -> generarReporteConsola();
                case 0 -> System.out.println("Hasta luego.");
                default -> System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
    }
}

