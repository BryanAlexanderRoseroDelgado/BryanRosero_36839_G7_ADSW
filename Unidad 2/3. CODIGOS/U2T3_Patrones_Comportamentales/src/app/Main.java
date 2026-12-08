package app;

import modelo.mediator.CentralAcademicaMediator;
import vista.ConsolaView;
import vista.VentanaPrincipal;

import java.awt.GraphicsEnvironment;

/**
 * Punto de entrada del proyecto CRUD Estudiantes (Iterator, Mediator y State).
 */
public class Main {
    public static void main(String[] args) {
        try {
            boolean modoConsola = false;
            String rutaDatos = "datos/estudiantes.txt";
            for (String arg : args) {
                if ("--consola".equalsIgnoreCase(arg)) {
                    modoConsola = true;
                } else {
                    rutaDatos = arg;
                }
            }

            CentralAcademicaMediator mediador = new CentralAcademicaMediator(rutaDatos);
            if (modoConsola || GraphicsEnvironment.isHeadless()) {
                new ConsolaView(mediador).ejecutar();
            } else {
                VentanaPrincipal.iniciar(mediador);
            }
        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
            System.exit(1);
        }
    }
}

