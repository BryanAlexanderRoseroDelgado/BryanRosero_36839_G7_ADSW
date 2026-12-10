package persistencia;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import modelo.Cancha;
import modelo.Pedido;
import modelo.Producto;
import modelo.Reserva;
import modelo.Usuario;
import patrones.state.Pago;
import util.SeguridadUtil;

/**
 * Almacén en memoria sincronizado con datos iniciales realistas de Canchas Don Pepito.
 */
public class AlmacenDatos {
    public final Map<String, Usuario> usuariosPorCorreo = new LinkedHashMap<>();
    public final Map<String, Usuario> sesionesPorToken = new ConcurrentHashMap<>();
    public final List<Producto> productos = new ArrayList<>();
    public final List<Cancha> canchas = new ArrayList<>();
    public final List<Reserva> reservas = new ArrayList<>();
    public final List<Pedido> pedidos = new ArrayList<>();
    public final List<Pago> pagos = new ArrayList<>();
    public final List<Map<String, Object>> trazaPatrones = new ArrayList<>();

    private int seqProd = 13;
    private int seqRes = 3;
    private int seqPed = 3;
    private int seqPag = 3;

    public AlmacenDatos() {
        cargarDatosIniciales();
    }

    public String siguienteIdProducto() { return String.format("PRD-%03d", seqProd++); }
    public String siguienteIdReserva() { return String.format("RES-%03d", seqRes++); }
    public String siguienteIdPedido() { return String.format("PED-%03d", seqPed++); }
    public String siguienteIdPago() { return String.format("PAG-%03d", seqPag++); }

    public synchronized void registrarTraza(String patron, String requisito, String detalle) {
        Map<String, Object> ev = new LinkedHashMap<>();
        ev.put("hora", LocalTime.now().withNano(0).toString());
        ev.put("patron", patron);
        ev.put("requisito", requisito);
        ev.put("detalle", detalle);
        trazaPatrones.add(0, ev);
        if (trazaPatrones.size() > 40) {
            trazaPatrones.remove(trazaPatrones.size() - 1);
        }
    }

    private void cargarDatosIniciales() {
        long ahora = System.currentTimeMillis();
        String hoy = LocalDate.now().toString();

        // Usuarios de prueba por rol (RF-002)
        usuariosPorCorreo.put("admin@donpepito.ec", new Usuario(
            "USR-001", "Bryan Rosero (Admin)", "admin@donpepito.ec", "ADMINISTRADOR",
            SeguridadUtil.hashPassword("Admin123!")
        ));
        usuariosPorCorreo.put("vendedor@donpepito.ec", new Usuario(
            "USR-002", "Victoria Díaz (Vendedor)", "vendedor@donpepito.ec", "VENDEDOR",
            SeguridadUtil.hashPassword("Vendedor123!")
        ));
        usuariosPorCorreo.put("cliente@donpepito.ec", new Usuario(
            "USR-003", "Benjamín Robalino (Cliente)", "cliente@donpepito.ec", "CLIENTE",
            SeguridadUtil.hashPassword("Cliente123!")
        ));

        // 12 Productos iniciales (> 8 para demostrar paginación RF-010 de máx 8/pág)
        productos.add(new Producto("PRD-001", "Gatorade Frutas Tropicales 500ml", "Hidratación", 1.50, 24));
        productos.add(new Producto("PRD-002", "Agua Mineral Tesalia 600ml", "Hidratación", 0.75, 40));
        productos.add(new Producto("PRD-003", "Powerade Azul Mora 500ml", "Hidratación", 1.40, 18));
        productos.add(new Producto("PRD-004", "Coca-Cola Personal 500ml", "Bebidas", 1.25, 30));
        productos.add(new Producto("PRD-005", "Sprite Limón 500ml", "Bebidas", 1.25, 22));
        productos.add(new Producto("PRD-006", "Jugo Del Valle Naranja 450ml", "Bebidas", 1.10, 16));
        productos.add(new Producto("PRD-007", "Papas Ruffles Original", "Snacks", 0.85, 28));
        productos.add(new Producto("PRD-008", "Doritos Nacho Queso", "Snacks", 0.90, 20));
        productos.add(new Producto("PRD-009", "Hamburguesa Clásica de Parrilla", "Comida Rápida", 3.50, 14));
        productos.add(new Producto("PRD-010", "Hot Dog Especial Don Pepito", "Comida Rápida", 2.25, 18));
        productos.add(new Producto("PRD-011", "Salchipapas Mixtas", "Comida Rápida", 2.75, 15));
        productos.add(new Producto("PRD-012", "Alquiler Chalecos (Juego x6)", "Accesorios", 4.00, 8));

        // 3 Canchas del complejo (RF-022)
        canchas.add(new Cancha("CAN-01", "Cancha 1 — Ecuavóley Sintética", "Ecuavóley", 12.00, 8, 22));
        canchas.add(new Cancha("CAN-02", "Cancha 2 — Fútbol 7 Iluminada", "Fútbol 7", 25.00, 8, 22));
        canchas.add(new Cancha("CAN-03", "Cancha 3 — Ecuavóley Cubierta", "Ecuavóley", 15.00, 8, 22));

        // Datos iniciales de demostración para reservas, pedidos y pagos
        Reserva res1 = new Reserva("RES-001", "CAN-01", "Cancha 1 — Ecuavóley Sintética",
            "cliente@donpepito.ec", hoy, 18, 12.00);
        res1.setEstado("confirmada");
        reservas.add(res1);

        Pago pag1 = new Pago("PAG-001", "RESERVA", "RES-001", "cliente@donpepito.ec",
            "TRANSFERENCIA", 12.00, hoy, ahora - 180000);
        pag1.confirmar(true, "BP-INIT1800", java.time.Instant.now().toString());
        pagos.add(pag1);

        Reserva res2 = new Reserva("RES-002", "CAN-02", "Cancha 2 — Fútbol 7 Iluminada",
            "cliente@donpepito.ec", hoy, 19, 25.00);
        reservas.add(res2); // pendiente_pago

        Pago pag2 = new Pago("PAG-002", "RESERVA", "RES-002", "cliente@donpepito.ec",
            "EFECTIVO", 25.00, hoy, ahora - 60000);
        pagos.add(pag2); // pendiente

        List<Pedido.Linea> lineasIni = List.of(
            new Pedido.Linea("PRD-001", "Gatorade Frutas Tropicales 500ml", 2, 1.50),
            new Pedido.Linea("PRD-009", "Hamburguesa Clásica de Parrilla", 1, 3.50)
        );
        Pedido ped1 = new Pedido("PED-001", "cliente@donpepito.ec", "Cancha 1 (Grada)",
            lineasIni, 6.50, hoy, ahora - 300000);
        ped1.setEstado("confirmado");
        pedidos.add(ped1);

        registrarTraza("Sistema", "Inicio SPR", "Datos iniciales cargados (12 productos, 3 canchas, 3 roles RBAC).");
    }
}
