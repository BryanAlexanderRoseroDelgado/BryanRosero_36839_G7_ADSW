import java.nio.file.Path;
import persistencia.AlmacenDatos;
import servicio.SistemaSPR;
import servidor.ApiServer;

/**
 * Punto de entrada del prototipo funcional SPR + GI (Canchas Don Pepito).
 */
public class Main {
    public static void main(String[] args) throws Exception {
        int port = 8080;
        String envPort = System.getenv("SPR_PORT");
        if (envPort != null && !envPort.isBlank()) {
            port = Integer.parseInt(envPort.trim());
        } else if (args.length > 0) {
            port = Integer.parseInt(args[0].trim());
        }

        AlmacenDatos almacen = new AlmacenDatos();
        SistemaSPR sistema = new SistemaSPR(almacen);
        Path webDir = Path.of("web").toAbsolutePath().normalize();

        ApiServer server = new ApiServer(sistema, webDir, port);
        server.iniciar();

        System.out.println("============================================================");
        System.out.println(" SPR + GI Canchas Don Pepito iniciado en http://localhost:" + port);
        System.out.println(" Sprints 1, 2 y 3 activos | Patrones: Adapter, Strategy, State");
        System.out.println("============================================================");
    }
}
