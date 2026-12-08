package app;

import controlador.EstudianteController;
import controlador.GestionAcademicaFacade;
import vista.ConsolaView;
import vista.VentanaPrincipal;

import java.awt.GraphicsEnvironment;

/**
 * Punto de entrada de la aplicacion CRUD de Estudiantes en Java.
 * Inicia la interfaz grafica Swing por defecto (o ConsolaView con --consola o en entorno headless).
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

            GestionAcademicaFacade facade = new GestionAcademicaFacade(rutaDatos);
            EstudianteController controlador = new EstudianteController(facade);

            if (modoConsola || GraphicsEnvironment.isHeadless()) {
                new ConsolaView(controlador).ejecutar();
            } else {
                VentanaPrincipal.iniciar(controlador);
            }
        } catch (Exception error) {
            System.err.println("Error inesperado en el sistema: " + error.getMessage());
            System.exit(1);
        }
    }
}
