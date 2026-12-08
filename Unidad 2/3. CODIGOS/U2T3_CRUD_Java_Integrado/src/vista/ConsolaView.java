package vista;

import controlador.EstudianteController;
import modelo.Estudiante;
import modelo.iterator.IteradorEstudiantes;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Vista de consola interactiva (migrada desde ConsolaView.cpp).
 *
 * Interactua unicamente con EstudianteController/Facade, demostrando como el
 * patron Facade simplifica la capa de presentacion frente a 6 patrones internos.
 */
public class ConsolaView {
    private final EstudianteController controlador;
    private final Scanner scanner;

    public ConsolaView(EstudianteController controlador) {
        this.controlador = controlador;
        this.scanner = new Scanner(System.in);
    }

    private int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (!scanner.hasNextLine()) {
                return 0;
            }
            String linea = scanner.nextLine().trim();
            if (linea.isEmpty()) {
                System.out.println("Ingrese un numero entero valido.");
                continue;
            }
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero entero valido.");
            }
        }
    }

    private double leerDecimalObligatorio(String mensaje, double min, double max) {
        while (true) {
            System.out.print(mensaje);
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("No hay mas datos de entrada.");
            }
            String linea = scanner.nextLine().trim().replace(',', '.');
            if (linea.isEmpty()) {
                System.out.println("Este campo decimal es obligatorio.");
                continue;
            }
            try {
                double valor = Double.parseDouble(linea);
                if (valor < min || valor > max) {
                    System.out.printf(Locale.US, "El valor debe estar entre %.2f y %.2f.%n", min, max);
                    continue;
                }
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero decimal valido (ejemplo: 15.50).");
            }
        }
    }

    private String leerTextoObligatorio(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("No hay mas datos de entrada.");
            }
            String linea = scanner.nextLine().trim();
            if (!linea.isEmpty()) {
                return linea;
            }
            System.out.println("El campo es obligatorio y no puede quedar vacio.");
        }
    }

    private boolean leerSiNo(String mensaje) {
        while (true) {
            String resp = leerTextoObligatorio(mensaje + " (S/N): ");
            if (resp.equalsIgnoreCase("S") || resp.equalsIgnoreCase("SI")) {
                return true;
            }
            if (resp.equalsIgnoreCase("N") || resp.equalsIgnoreCase("NO")) {
                return false;
            }
            System.out.println("Responda S o N.");
        }
    }

    private void registrar() {
        try {
            System.out.println("\n--- Registrar Estudiante (Campos Obligatorios) ---");
            String id = leerTextoObligatorio("ID (L00XXXXXX, ej. L00412021): ");
            String apellidos = leerTextoObligatorio("Apellidos: ");
            String nombres = leerTextoObligatorio("Nombres: ");
            String email = leerTextoObligatorio("Email: ");
            double p1 = leerDecimalObligatorio("Nota Primer Parcial (0.00 - 20.00): ", 0.0, 20.0);
            double p2 = leerDecimalObligatorio("Nota Segundo Parcial (0.00 - 20.00): ", 0.0, 20.0);
            double p3 = leerDecimalObligatorio("Nota Tercer Parcial (0.00 - 20.00): ", 0.0, 20.0);

            Estudiante est = controlador.registrar(id, apellidos, nombres, email, p1, p2, p3);
            System.out.println("Estudiante registrado correctamente:");
            mostrar(est);
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    private void consultar() {
        try {
            System.out.println("\n--- Consultar Estudiantes (Patron Iterator) ---");
            System.out.println("1. Buscar por ID");
            System.out.println("2. Listar todos");
            System.out.println("3. Filtrar por resultado (APROBADO / NO APROBADO)");
            System.out.println("4. Filtrar por estado academico (State)");
            System.out.println("5. Ver ranking por promedio descendente");
            int sub = leerEntero("Seleccione consulta: ");

            switch (sub) {
                case 1 -> {
                    String id = leerTextoObligatorio("ID (L00XXXXXX): ");
                    mostrar(controlador.consultarPorId(id));
                }
                case 2 -> imprimirIterador(controlador.iterarTodos(), "Listado general");
                case 3 -> {
                    String res = leerTextoObligatorio("Resultado (APROBADO / NO APROBADO): ");
                    imprimirIterador(controlador.iterarPorResultado(res), "Filtro resultado: " + res);
                }
                case 4 -> {
                    String estado = leerTextoObligatorio("Estado (APROBADO / SUPLETORIO / REPROBADO / EN_CURSO / SIN_CALIFICAR): ");
                    imprimirIterador(controlador.iterarPorEstado(estado), "Filtro estado: " + estado);
                }
                case 5 -> imprimirIterador(controlador.iterarRanking(), "Ranking por promedio");
                default -> System.out.println("Subopcion no valida.");
            }
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    private void imprimirIterador(IteradorEstudiantes it, String titulo) {
        System.out.println("\n=== " + titulo + " ===");
        int count = 0;
        while (it.tieneSiguiente()) {
            count++;
            System.out.println("--- #" + count + " ---");
            mostrar(it.siguiente());
        }
        if (count == 0) {
            System.out.println("No se encontraron estudiantes para este criterio.");
        }
    }

    private void modificarDatos() {
        try {
            String id = leerTextoObligatorio("ID del estudiante (L00XXXXXX): ");
            String apellidos = leerTextoObligatorio("Nuevos apellidos: ");
            String nombres = leerTextoObligatorio("Nuevos nombres: ");
            String email = leerTextoObligatorio("Nuevo email: ");
            Estudiante est = controlador.modificarDatos(id, apellidos, nombres, email);
            System.out.println("Datos personales actualizados.");
            mostrar(est);
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    private void eliminar() {
        try {
            String id = leerTextoObligatorio("ID del estudiante a eliminar (L00XXXXXX): ");
            controlador.eliminar(id);
            System.out.println("Estudiante eliminado.");
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    private void gestionarNotasParciales() {
        try {
            System.out.println("\n--- Gestion de Notas Parciales (Composite + State + Mediator) ---");
            System.out.println("1. Actualizar notas directas de los 3 parciales");
            System.out.println("2. Actualizar nota directa de un parcial especifico (1, 2 o 3)");
            System.out.println("3. Agregar rubro ponderado a un parcial (Composite)");
            System.out.println("4. Ver arbol jerarquico de calificaciones (Composite)");
            int sub = leerEntero("Opcion: ");
            String id = leerTextoObligatorio("ID del estudiante (L00XXXXXX): ");

            switch (sub) {
                case 1 -> {
                    double p1 = leerDecimalObligatorio("Nota Primer Parcial (0-20): ", 0.0, 20.0);
                    double p2 = leerDecimalObligatorio("Nota Segundo Parcial (0-20): ", 0.0, 20.0);
                    double p3 = leerDecimalObligatorio("Nota Tercer Parcial (0-20): ", 0.0, 20.0);
                    Estudiante est = controlador.actualizarTresParciales(id, p1, p2, p3);
                    mostrar(est);
                }
                case 2 -> {
                    int num = leerEntero("Numero de parcial (1, 2 o 3): ");
                    double nota = leerDecimalObligatorio("Nueva nota (0-20): ", 0.0, 20.0);
                    Estudiante est = controlador.actualizarUnParcial(id, num, nota);
                    mostrar(est);
                }
                case 3 -> {
                    int num = leerEntero("Numero de parcial (1, 2 o 3): ");
                    String rubro = leerTextoObligatorio("Nombre del rubro (ej. Taller, Prueba, Examen): ");
                    double nota = leerDecimalObligatorio("Nota del rubro (0-20): ", 0.0, 20.0);
                    double peso = leerDecimalObligatorio("Peso relativo (ej. 0.30 o 30): ", 0.01, 100.0);
                    Estudiante est = controlador.agregarRubroParcial(id, num, rubro, nota, peso);
                    System.out.println("Rubro agregado al arbol Composite:");
                    System.out.println(controlador.obtenerDetalleComposite(est.getId()));
                    mostrar(est);
                }
                case 4 -> System.out.println("\n" + controlador.obtenerDetalleComposite(id));
                default -> System.out.println("Subopcion no valida.");
            }
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    private void gestionarDecoradores() {
        try {
            System.out.println("\n--- Reglas y Bonos Academicos (Patron Decorator) ---");
            String id = leerTextoObligatorio("ID del estudiante (L00XXXXXX): ");
            boolean asistencia = leerSiNo("Aplica asistencia destacada (+0.50)?");
            boolean proyecto = leerSiNo("Aplica proyecto integrador (+1.00)?");
            double penalizacion = leerDecimalObligatorio("Penalizacion por atrasos (0.00 - 20.00): ", 0.0, 20.0);

            controlador.configurarReglasDecorator(id, asistencia, proyecto, penalizacion);
            String descripcion = controlador.describirCalculoDecorado(id, true, true, true, true);
            double notaDecorada = controlador.calcularNotaFinalDecorada(id, true, true, true, true);
            System.out.printf(Locale.US, "Nota Final con Decoradores: %.2f/20%n", notaDecorada);
            System.out.println("Cadena Decorator: " + descripcion);
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    private void gestionarEstadoYSupletorio() {
        try {
            System.out.println("\n--- Ciclo Academico y Supletorio (Patron State) ---");
            String id = leerTextoObligatorio("ID del estudiante (L00XXXXXX): ");
            Estudiante est = controlador.consultarPorId(id);
            System.out.println("Estado actual: " + est.getNombreEstado());
            System.out.println("Diagnostico: " + est.obtenerDiagnosticoEstado());
            if (leerSiNo("Desea registrar nota de examen supletorio?")) {
                double notaSup = leerDecimalObligatorio("Nota supletorio (0-20): ", 0.0, 20.0);
                Estudiante actualizado = controlador.aplicarSupletorio(id, notaSup);
                System.out.println("Nuevo estado: " + actualizado.getNombreEstado());
                System.out.println("Diagnostico: " + actualizado.obtenerDiagnosticoEstado());
            }
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    private void emitirCertificado() {
        try {
            String id = leerTextoObligatorio("ID del estudiante (L00XXXXXX): ");
            System.out.println("\n" + controlador.emitirCertificado(id));
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    private void verAlertasYAuditoria() {
        System.out.println("\n--- Alertas Academicas (Mediator -> ServicioAlertas) ---");
        List<String> alertas = controlador.obtenerAlertas();
        if (alertas.isEmpty()) {
            System.out.println("Sin alertas registradas en esta sesion.");
        } else {
            alertas.forEach(System.out::println);
        }

        System.out.println("\n--- Bitacora de Auditoria (Mediator -> BitacoraAuditoria) ---");
        List<String> auditoria = controlador.obtenerAuditoria();
        if (auditoria.isEmpty()) {
            System.out.println("Sin eventos registrados en esta sesion.");
        } else {
            auditoria.forEach(System.out::println);
        }
    }

    private void mostrar(Estudiante est) {
        System.out.printf(
            Locale.US,
            "ID: %s | Apellidos: %s | Nombres: %s | Email: %s%n"
                + "  Notas -> P1: %.2f | P2: %.2f | P3: %.2f | Promedio (calc.): %.2f%n"
                + "  Resultado: %s | Estado (State): %s%n",
            est.getId(), est.getApellidos(), est.getNombres(), est.getEmail(),
            est.getNotaParcial(1), est.getNotaParcial(2), est.getNotaParcial(3),
            est.getPromedio(), est.getResultado(), est.getNombreEstado()
        );
    }

    private void mostrarError(Exception error) {
        System.out.println("Error: " + error.getMessage());
    }

    public void ejecutar() {
        int opcion;
        do {
            System.out.println("\n=== CRUD DE ESTUDIANTES Y CALIFICACIONES (JAVA - 6 PATRONES) ===");
            System.out.println("1. Registrar estudiante (ID, Apellidos, Nombres, Email, P1, P2, P3)");
            System.out.println("2. Consultar estudiantes (ID, Todos, Filtro, Ranking - Iterator)");
            System.out.println("3. Modificar datos personales (Apellidos, Nombres, Email)");
            System.out.println("4. Eliminar estudiante");
            System.out.println("5. Gestionar notas de 1er, 2do y 3er parcial / Rubros (Composite)");
            System.out.println("6. Configurar bonos/penalizaciones y calcular nota final (Decorator)");
            System.out.println("7. Consultar estado academico / Registrar supletorio (State)");
            System.out.println("8. Emitir certificado de aprobacion (Facade + State + Decorator)");
            System.out.println("9. Ver alertas academicas y bitacora de auditoria (Mediator)");
            System.out.println("0. Salir");
            opcion = leerEntero("Opcion: ");

            switch (opcion) {
                case 1 -> registrar();
                case 2 -> consultar();
                case 3 -> modificarDatos();
                case 4 -> eliminar();
                case 5 -> gestionarNotasParciales();
                case 6 -> gestionarDecoradores();
                case 7 -> gestionarEstadoYSupletorio();
                case 8 -> emitirCertificado();
                case 9 -> verAlertasYAuditoria();
                case 0 -> System.out.println("Hasta luego.");
                default -> System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
    }
}

