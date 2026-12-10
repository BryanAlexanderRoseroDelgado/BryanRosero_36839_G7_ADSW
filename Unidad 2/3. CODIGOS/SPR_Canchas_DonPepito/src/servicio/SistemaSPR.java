package servicio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import modelo.Cancha;
import modelo.Pedido;
import modelo.Producto;
import modelo.Reserva;
import modelo.Usuario;
import patrones.adapter.AdaptadorBancoPichincha;
import patrones.adapter.AdaptadorSandbox;
import patrones.adapter.ApiBancoPichinchaSDK;
import patrones.adapter.GestorPagoTransferencia;
import patrones.adapter.RespuestaBancaria;
import patrones.state.Pago;
import patrones.strategy.DatosReporte;
import patrones.strategy.EstrategiaExportacion;
import patrones.strategy.ExportacionExcelStrategy;
import patrones.strategy.ExportacionPDFStrategy;
import patrones.strategy.GeneradorReportes;
import patrones.strategy.TipoReporte;
import persistencia.AlmacenDatos;
import util.SeguridadUtil;

/**
 * Servicio central sincronizado que implementa los 3 Sprints de backlog1G7.xlsx
 * aplicando Adapter (RF-040), Strategy (RF-044) y State (RF-038, RF-040).
 */
public class SistemaSPR {
    private final AlmacenDatos db;
    private final AdaptadorBancoPichincha adaptadorProduccion =
        new AdaptadorBancoPichincha(new ApiBancoPichinchaSDK());
    private final AdaptadorSandbox adaptadorSandbox = new AdaptadorSandbox();
    private final GestorPagoTransferencia gestorTransferencia =
        new GestorPagoTransferencia(adaptadorSandbox);
    private final GeneradorReportes generadorReportes =
        new GeneradorReportes(new ExportacionPDFStrategy());

    public SistemaSPR(AlmacenDatos db) {
        this.db = db;
    }

    // =========================================================================
    // SPRINT 1: RF-002 (Login/Bloqueo), RF-007 (Registro), RF-010 (Paginación)
    // =========================================================================

    public synchronized Map<String, Object> login(String correo, String password) {
        String key = correo == null ? "" : correo.trim().toLowerCase();
        Usuario u = db.usuariosPorCorreo.get(key);
        if (u == null) {
            throw new IllegalArgumentException("Credenciales inválidas.");
        }
        long ahora = System.currentTimeMillis();
        long bloqueoRestante = u.segundosBloqueoRestantes(ahora);
        if (bloqueoRestante > 0) {
            throw new IllegalStateException(
                "Cuenta bloqueada temporalmente (RF-002). Tiempo restante: " + bloqueoRestante + " s."
            );
        }
        if (!SeguridadUtil.verificarPassword(password, u.getPasswordHash())) {
            u.registrarIntentoFallido(ahora);
            long nuevoBloqueo = u.segundosBloqueoRestantes(ahora);
            if (nuevoBloqueo > 0) {
                throw new IllegalStateException(
                    "Demasiados intentos fallidos (5). Cuenta bloqueada por 5 minutos (" + nuevoBloqueo + " s)."
                );
            }
            int restantes = 5 - u.getIntentosFallidos();
            throw new IllegalArgumentException(
                "Contraseña incorrecta. Te quedan " + restantes + " intentos antes del bloqueo de 5 min."
            );
        }
        u.reiniciarIntentos();
        String token = SeguridadUtil.nuevoTokenSesion();
        db.sesionesPorToken.put(token, u);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("token", token);
        res.put("usuario", u.toPublicMap());
        return res;
    }

    public synchronized Map<String, Object> registrarCliente(String nombre, String correo, String password) {
        if (nombre == null || nombre.isBlank() || correo == null || !correo.contains("@")) {
            throw new IllegalArgumentException("Nombre y correo válido son obligatorios.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
        }
        String key = correo.trim().toLowerCase();
        if (db.usuariosPorCorreo.containsKey(key)) {
            throw new IllegalArgumentException("Ya existe una cuenta registrada con ese correo.");
        }
        String id = "USR-" + String.format("%03d", db.usuariosPorCorreo.size() + 1);
        Usuario nuevo = new Usuario(id, nombre.trim(), key, "CLIENTE", SeguridadUtil.hashPassword(password));
        db.usuariosPorCorreo.put(key, nuevo);
        return login(key, password);
    }

    public Usuario autenticar(String token) {
        if (token == null || token.isBlank()) return null;
        return db.sesionesPorToken.get(token);
    }

    public synchronized Producto registrarProducto(Usuario actor, String nombre, String categoria,
                                                   double precio, int stock) {
        exigirRol(actor, "ADMINISTRADOR");
        if (nombre == null || nombre.isBlank() || categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("Nombre y categoría son obligatorios (RF-007).");
        }
        if (precio <= 0 || Math.round(precio * 100.0) != Math.rint(precio * 10000.0) / 100.0) {
            // Validación limpia a 2 decimales
            double redondeado = Math.round(precio * 100.0) / 100.0;
            if (Math.abs(precio - redondeado) > 1e-6 || precio <= 0) {
                throw new IllegalArgumentException("RF-007: el precio debe ser positivo y máximo con 2 decimales.");
            }
        }
        if (stock < 0) {
            throw new IllegalArgumentException("El stock inicial no puede ser negativo.");
        }
        for (Producto p : db.productos) {
            if (p.getNombre().equalsIgnoreCase(nombre.trim())
                    && p.getCategoria().equalsIgnoreCase(categoria.trim())) {
                throw new IllegalArgumentException(
                    "RF-007: ya existe un producto '" + nombre.trim() + "' en la categoría '" + categoria.trim() + "'."
                );
            }
        }
        Producto creado = new Producto(db.siguienteIdProducto(), nombre.trim(), categoria.trim(), precio, stock);
        db.productos.add(creado);
        return creado;
    }

    public synchronized Map<String, Object> consultarProductosPaginados(String q, String categoria, int page) {
        liberarReservasTemporalesVencidas();
        long t0 = System.nanoTime();
        String filtroTexto = q == null ? "" : q.trim().toLowerCase();
        String filtroCat = categoria == null ? "" : categoria.trim();

        List<Producto> filtrados = new ArrayList<>();
        for (Producto p : db.productos) {
            boolean okTxt = filtroTexto.isEmpty() || p.getNombre().toLowerCase().contains(filtroTexto);
            boolean okCat = filtroCat.isEmpty() || "TODAS".equalsIgnoreCase(filtroCat)
                || p.getCategoria().equalsIgnoreCase(filtroCat);
            if (okTxt && okCat) filtrados.add(p);
        }

        // Regla RF-010: máximo 8 productos por página
        int pageSize = 8;
        int totalItems = filtrados.size();
        int totalPages = Math.max(1, (int) Math.ceil(totalItems / (double) pageSize));
        int pageActual = Math.max(1, Math.min(page, totalPages));
        int from = (pageActual - 1) * pageSize;
        int to = Math.min(from + pageSize, totalItems);

        List<Map<String, Object>> items = new ArrayList<>();
        for (int i = from; i < to; i++) {
            items.add(filtrados.get(i).toMap());
        }

        List<String> categorias = new ArrayList<>();
        for (Producto p : db.productos) {
            if (!categorias.contains(p.getCategoria())) categorias.add(p.getCategoria());
        }

        long elapsedMs = Math.max(1L, (System.nanoTime() - t0) / 1_000_000L);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("items", items);
        res.put("page", pageActual);
        res.put("pageSize", pageSize);
        res.put("totalItems", totalItems);
        res.put("totalPages", totalPages);
        res.put("categorias", categorias);
        res.put("responseTimeMs", elapsedMs);
        return res;
    }

    // =========================================================================
    // SPRINT 2: RF-022, RF-023 (Reservas ACID) y RF-030 (Stock temporal 5 min)
    // =========================================================================

    public synchronized Map<String, Object> consultarDisponibilidadCanchas(String fechaStr) {
        liberarReservasTemporalesVencidas();
        String fecha = (fechaStr == null || fechaStr.isBlank()) ? LocalDate.now().toString() : fechaStr.trim();

        List<Map<String, Object>> canchasOut = new ArrayList<>();
        for (Cancha c : db.canchas) {
            Map<String, Object> cm = c.toMap();
            List<Map<String, Object>> franjas = new ArrayList<>();
            for (int h = c.getHoraApertura(); h < c.getHoraCierre(); h++) {
                Reserva ocupante = buscarReservaActiva(c.getId(), fecha, h);
                Map<String, Object> slot = new LinkedHashMap<>();
                slot.put("horaInicio", h);
                slot.put("etiqueta", String.format("%02d:00 - %02d:00", h, h + 1));
                slot.put("estado", ocupante == null ? "LIBRE" : ocupante.getEstado().toUpperCase());
                slot.put("idReserva", ocupante == null ? "" : ocupante.getId());
                franjas.add(slot);
            }
            cm.put("franjas", franjas);
            canchasOut.add(cm);
        }

        List<Map<String, Object>> reservasList = new ArrayList<>();
        for (int i = db.reservas.size() - 1; i >= 0; i--) {
            reservasList.add(db.reservas.get(i).toMap());
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("fecha", fecha);
        out.put("canchas", canchasOut);
        out.put("reservas", reservasList);
        return out;
    }

    public synchronized Map<String, Object> crearReserva(Usuario actor, String idCancha, String fechaStr,
                                                       int horaInicio, String metodoPago) {
        exigirAutenticado(actor);
        liberarReservasTemporalesVencidas();

        Cancha cancha = db.canchas.stream()
            .filter(c -> c.getId().equals(idCancha))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Cancha no encontrada."));

        LocalDate fecha;
        try {
            fecha = LocalDate.parse(fechaStr.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("Formato de fecha inválido (use YYYY-MM-DD).");
        }

        LocalDate hoy = LocalDate.now();
        if (fecha.isBefore(hoy)) {
            throw new IllegalArgumentException("RF-023: no se permiten reservas en fechas pasadas.");
        }
        if (ChronoUnit.DAYS.between(hoy, fecha) > 30) {
            throw new IllegalArgumentException("RF-022: anticipación máxima permitida de 30 días.");
        }
        if (fecha.equals(hoy) && horaInicio <= LocalTime.now().getHour()) {
            throw new IllegalArgumentException("RF-023: el horario seleccionado ya pasó para el día de hoy.");
        }
        if (horaInicio < cancha.getHoraApertura() || horaInicio >= cancha.getHoraCierre()) {
            throw new IllegalArgumentException(
                "RF-022: fuera del horario de atención (" + cancha.getHoraApertura() + ":00 - " + cancha.getHoraCierre() + ":00)."
            );
        }

        // Bloqueo atómico anti-solapamiento (RF-023 / RNF-006)
        if (buscarReservaActiva(idCancha, fecha.toString(), horaInicio) != null) {
            throw new IllegalStateException(
                "RF-023 (Bloqueo atómico): esa franja horaria ya está reservada o pendiente de pago."
            );
        }

        Reserva reserva = new Reserva(
            db.siguienteIdReserva(), cancha.getId(), cancha.getNombre(),
            actor.getCorreo(), fecha.toString(), horaInicio, cancha.getTarifaHora()
        );
        db.reservas.add(reserva);

        // Iniciar pago asociado en estado "pendiente" usando Patrón State (RF-038)
        Pago pago = iniciarPagoInterno("RESERVA", reserva.getId(), actor.getCorreo(),
            metodoPago, reserva.getMonto(), fecha.toString());

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("reserva", reserva.toMap());
        out.put("pago", pago.toMap(System.currentTimeMillis()));
        return out;
    }

    public synchronized Map<String, Object> crearPedido(Usuario actor, String zonaEntrega,
                                                      List<Map<String, Object>> itemsReq,
                                                      String metodoPago) {
        exigirAutenticado(actor);
        liberarReservasTemporalesVencidas();

        if (zonaEntrega == null || zonaEntrega.isBlank()) {
            throw new IllegalArgumentException("Debe indicar una zona o cancha de entrega.");
        }
        if (itemsReq == null || itemsReq.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe incluir al menos un producto.");
        }

        // Validar 100% disponibilidad antes de descontar (RF-030)
        List<Pedido.Linea> lineas = new ArrayList<>();
        List<Producto> prods = new ArrayList<>();
        List<Integer> cants = new ArrayList<>();
        double total = 0.0;

        for (Map<String, Object> req : itemsReq) {
            String idProd = String.valueOf(req.get("idProducto"));
            int cant = ((Number) req.get("cantidad")).intValue();
            if (cant <= 0) throw new IllegalArgumentException("Cantidad inválida en producto.");
            Producto prod = db.productos.stream()
                .filter(p -> p.getId().equals(idProd))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + idProd));
            if (prod.getStockDisponible() < cant) {
                throw new IllegalStateException(
                    "RF-030: stock insuficiente para '" + prod.getNombre() + "' (disponible: " + prod.getStockDisponible() + ")."
                );
            }
            prods.add(prod);
            cants.add(cant);
            lineas.add(new Pedido.Linea(prod.getId(), prod.getNombre(), cant, prod.getPrecio()));
            total += prod.getPrecio() * cant;
        }

        // Reserva temporal de stock por 5 minutos (RF-030)
        for (int i = 0; i < prods.size(); i++) {
            prods.get(i).reservarTemporalmente(cants.get(i));
        }

        long ahora = System.currentTimeMillis();
        String hoy = LocalDate.now().toString();
        Pedido pedido = new Pedido(
            db.siguienteIdPedido(), actor.getCorreo(), zonaEntrega.trim(), lineas, total, hoy, ahora
        );
        db.pedidos.add(pedido);

        Pago pago = iniciarPagoInterno("PEDIDO", pedido.getId(), actor.getCorreo(),
            metodoPago, pedido.getTotal(), hoy);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("pedido", pedido.toMap(ahora));
        out.put("pago", pago.toMap(ahora));
        return out;
    }

    public synchronized Map<String, Object> listarPedidosYPagos(Usuario actor) {
        liberarReservasTemporalesVencidas();
        long ahora = System.currentTimeMillis();
        boolean veTodo = actor != null && ("ADMINISTRADOR".equals(actor.getRol()) || "VENDEDOR".equals(actor.getRol()));

        List<Map<String, Object>> pedOut = new ArrayList<>();
        for (int i = db.pedidos.size() - 1; i >= 0; i--) {
            Pedido p = db.pedidos.get(i);
            if (veTodo || (actor != null && p.getCorreoCliente().equals(actor.getCorreo()))) {
                pedOut.add(p.toMap(ahora));
            }
        }

        List<Map<String, Object>> pagOut = new ArrayList<>();
        for (int i = db.pagos.size() - 1; i >= 0; i--) {
            Pago pg = db.pagos.get(i);
            if (veTodo || (actor != null && pg.getCorreoCliente().equals(actor.getCorreo()))) {
                pagOut.add(pg.toMap(ahora));
            }
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("pedidos", pedOut);
        res.put("pagos", pagOut);
        res.put("proveedorBancario", gestorTransferencia.getServicioBancario().nombreProveedor());
        res.put("trazaPatrones", new ArrayList<>(db.trazaPatrones));
        return res;
    }

    // =========================================================================
    // SPRINT 3: RF-038 (State) + RF-040 (Adapter) + RF-044 (Strategy)
    // =========================================================================

    private Pago iniciarPagoInterno(String tipoRecurso, String idRecurso, String correo,
                                    String metodoPago, double monto, String fecha) {
        String metodo = (metodoPago != null && metodoPago.equalsIgnoreCase("TRANSFERENCIA"))
            ? "TRANSFERENCIA"
            : "EFECTIVO";
        Pago pago = new Pago(
            db.siguienteIdPago(), tipoRecurso, idRecurso, correo, metodo, monto,
            fecha, System.currentTimeMillis()
        );
        db.pagos.add(pago);
        db.registrarTraza("State", "RF-038",
            "Pago " + pago.getIdPago() + " creado en EstadoPagoPendiente (" + metodo + ", $" + String.format(Locale.US, "%.2f", monto) + ").");
        return pago;
    }

    public synchronized Map<String, Object> procesarPago(Usuario actor, String idPago,
                                                       String ambienteBanco, String tokenTransaccion) {
        exigirAutenticado(actor);
        liberarReservasTemporalesVencidas();
        Pago pago = buscarPago(idPago);

        if ("EFECTIVO".equals(pago.getMetodoPago())) {
            if (!"ADMINISTRADOR".equals(actor.getRol()) && !"VENDEDOR".equals(actor.getRol())) {
                throw new SecurityException("Solo un Vendedor o Administrador puede confirmar cobros en efectivo.");
            }
            pago.confirmar(true, "EF-" + pago.getIdPago(), java.time.Instant.now().toString());
            confirmarRecursoAsociado(pago);
            db.registrarTraza("State", "RF-038",
                "Pago " + pago.getIdPago() + " (Efectivo) transicionó a EstadoPagoConfirmado.");
            return Map.of("pago", pago.toMap(System.currentTimeMillis()));
        }

        // Método TRANSFERENCIA: primero usar Patrón Adapter (RF-040)
        if ("PRODUCCION".equalsIgnoreCase(ambienteBanco)) {
            gestorTransferencia.setServicioBancario(adaptadorProduccion);
        } else {
            gestorTransferencia.setServicioBancario(adaptadorSandbox);
        }

        RespuestaBancaria resp = gestorTransferencia.validarTransferencia(tokenTransaccion, pago.getMonto());
        db.registrarTraza("Adapter", "RF-040",
            gestorTransferencia.getServicioBancario().nombreProveedor()
                + " | token=" + tokenTransaccion + " -> " + resp.getCodigoEstado()
                + " (intentos=" + resp.getIntentosRealizados()
                + ", idempotente=" + resp.isDesdeCacheIdempotente() + ")");

        if (resp.isConfirmado()) {
            pago.confirmar(true, resp.getReferenciaBanco(), resp.getMarcaTiempo());
            confirmarRecursoAsociado(pago);
            db.registrarTraza("State", "RF-038/RF-040",
                "Pago " + pago.getIdPago() + " transicionó a EstadoPagoConfirmado (ref=" + resp.getReferenciaBanco() + ").");
        } else {
            pago.rechazar(resp.getMensaje());
            liberarRecursoAsociado(pago);
            db.registrarTraza("State", "RF-040",
                "Pago " + pago.getIdPago() + " transicionó a EstadoPagoRechazado y liberó " + pago.getIdRecursoAsociado() + ".");
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("pago", pago.toMap(System.currentTimeMillis()));
        res.put("respuestaBancaria", resp.toMap());
        return res;
    }

    public synchronized Map<String, Object> simularExpiracionPago(Usuario actor, String idPago) {
        exigirAutenticado(actor);
        Pago pago = buscarPago(idPago);
        pago.expirarPorTiempo();
        liberarRecursoAsociado(pago);
        db.registrarTraza("State", "RF-038",
            "Expiración 15 min simulada en " + pago.getIdPago() + " -> liberó " + pago.getIdRecursoAsociado() + ".");
        return Map.of("pago", pago.toMap(System.currentTimeMillis()));
    }

    public synchronized Map<String, Object> reembolsarPago(Usuario actor, String idPago) {
        exigirRol(actor, "ADMINISTRADOR", "VENDEDOR");
        Pago pago = buscarPago(idPago);
        pago.reembolsar();
        liberarRecursoAsociado(pago);
        db.registrarTraza("State", "RF-038",
            "Pago " + pago.getIdPago() + " transicionó de Confirmado a EstadoPagoReembolsado.");
        return Map.of("pago", pago.toMap(System.currentTimeMillis()));
    }

    // RF-044: Generación y exportación con Patrón Strategy
    public synchronized Map<String, Object> vistaPreviaReporte(Usuario actor, String tipoStr,
                                                             String inicioStr, String finStr, String metodoPago) {
        exigirRol(actor, "ADMINISTRADOR", "VENDEDOR");
        long t0 = System.nanoTime();
        DatosReporte datos = construirDatosReporte(tipoStr, inicioStr, finStr, metodoPago);
        long elapsedMs = Math.max(1L, (System.nanoTime() - t0) / 1_000_000L);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("tipoReporte", datos.getTipoReporte().name());
        res.put("fechaInicio", datos.getFechaInicio().toString());
        res.put("fechaFin", datos.getFechaFin().toString());
        res.put("filtroMetodoPago", datos.getFiltroMetodoPago());
        res.put("filas", datos.getFilas());
        res.put("totalTienda", datos.getTotalTienda());
        res.put("totalCanchas", datos.getTotalCanchas());
        res.put("totalDevoluciones", datos.getTotalDevoluciones());
        res.put("totalNeto", datos.getTotalNeto());
        res.put("responseTimeMs", elapsedMs);
        return res;
    }

    public synchronized ExportResult exportarReporte(Usuario actor, String tipoStr, String formatoStr,
                                                   String inicioStr, String finStr, String metodoPago) {
        exigirRol(actor, "ADMINISTRADOR", "VENDEDOR");
        DatosReporte datos = construirDatosReporte(tipoStr, inicioStr, finStr, metodoPago);
        EstrategiaExportacion estrategia = "EXCEL".equalsIgnoreCase(formatoStr) || "CSV".equalsIgnoreCase(formatoStr)
            ? new ExportacionExcelStrategy()
            : new ExportacionPDFStrategy();
        generadorReportes.establecerEstrategia(estrategia);
        byte[] contenido = generadorReportes.generarYExportar(datos);

        db.registrarTraza("Strategy", "RF-044",
            "Reporte " + datos.getTipoReporte() + " exportado con " + estrategia.nombreEstrategia()
                + " (" + contenido.length + " bytes).");

        String nombreArchivo = "reporte_" + datos.getTipoReporte().name().toLowerCase()
            + "_" + datos.getFechaInicio() + "." + estrategia.obtenerExtension();
        return new ExportResult(contenido, estrategia.obtenerContentType(), nombreArchivo);
    }

    public record ExportResult(byte[] bytes, String contentType, String filename) {}

    private DatosReporte construirDatosReporte(String tipoStr, String inicioStr, String finStr, String metodoPago) {
        liberarReservasTemporalesVencidas();
        TipoReporte tipo = TipoReporte.desdeTexto(tipoStr);
        LocalDate hoy = LocalDate.now();
        LocalDate inicio = (inicioStr == null || inicioStr.isBlank()) ? hoy.minusDays(7) : LocalDate.parse(inicioStr);
        LocalDate fin = (finStr == null || finStr.isBlank()) ? hoy : LocalDate.parse(finStr);
        String filtroMetodo = (metodoPago == null || metodoPago.isBlank()) ? "TODOS" : metodoPago.toUpperCase();

        List<String> filas = new ArrayList<>();
        double totalTienda = 0.0;
        double totalCanchas = 0.0;
        double totalDevoluciones = 0.0;

        switch (tipo) {
            case PRODUCTOS -> {
                for (Producto p : db.productos) {
                    filas.add(String.format(Locale.US, "%s (%s) | Precio: $%.2f | Disp: %d | Temp: %d",
                        p.getNombre(), p.getCategoria(), p.getPrecio(), p.getStockDisponible(), p.getStockReservadoTemporal()));
                }
            }
            case PEDIDOS -> {
                for (Pedido ped : db.pedidos) {
                    LocalDate fp = LocalDate.parse(ped.getFechaCreacion());
                    if (!fp.isBefore(inicio) && !fp.isAfter(fin)) {
                        filas.add(String.format(Locale.US, "%s | %s | Zona: %s | Total: $%.2f | Estado: %s",
                            ped.getId(), ped.getFechaCreacion(), ped.getZonaEntrega(), ped.getTotal(), ped.getEstado()));
                    }
                }
            }
            case RESERVAS -> {
                for (Reserva r : db.reservas) {
                    LocalDate fr = LocalDate.parse(r.getFecha());
                    if (!fr.isBefore(inicio) && !fr.isAfter(fin)) {
                        filas.add(String.format(Locale.US, "%s | %s (%02d:00-%02d:00) | %s | $%.2f | Estado: %s",
                            r.getId(), r.getFecha(), r.getHoraInicio(), r.getHoraInicio() + 1,
                            r.getNombreCancha(), r.getMonto(), r.getEstado()));
                    }
                }
            }
            case INGRESOS -> {
                for (Pago pg : db.pagos) {
                    LocalDate fpg = LocalDate.parse(pg.getFecha());
                    boolean enFecha = !fpg.isBefore(inicio) && !fpg.isAfter(fin);
                    boolean enMetodo = "TODOS".equals(filtroMetodo) || pg.getMetodoPago().equalsIgnoreCase(filtroMetodo);
                    if (!enFecha || !enMetodo) continue;

                    String est = pg.obtenerNombreEstado();
                    if ("confirmado".equals(est)) {
                        if ("PEDIDO".equals(pg.getTipoRecurso())) totalTienda += pg.getMonto();
                        else totalCanchas += pg.getMonto();
                        filas.add(String.format(Locale.US, "[CONFIRMADO] %s | %s %s | %s | +$%.2f (%s)",
                            pg.getIdPago(), pg.getTipoRecurso(), pg.getIdRecursoAsociado(),
                            pg.getMetodoPago(), pg.getMonto(), pg.getReferenciaBanco()));
                    } else if ("reembolsado".equals(est)) {
                        totalDevoluciones += pg.getMonto();
                        filas.add(String.format(Locale.US, "[DEVOLUCION] %s | %s %s | %s | -$%.2f",
                            pg.getIdPago(), pg.getTipoRecurso(), pg.getIdRecursoAsociado(),
                            pg.getMetodoPago(), pg.getMonto()));
                    }
                }
            }
        }

        return generadorReportes.construirDatos(
            tipo, inicio, fin, filtroMetodo, filas, totalTienda, totalCanchas, totalDevoluciones
        );
    }

    // =========================================================================
    // UTILIDADES INTERNAS Y LIBERACIÓN AUTOMÁTICA POR TIEMPO
    // =========================================================================

    private void liberarReservasTemporalesVencidas() {
        long ahora = System.currentTimeMillis();
        for (Pago pg : db.pagos) {
            if ("pendiente".equals(pg.obtenerNombreEstado()) && ahora >= pg.getExpiraAtMs()) {
                pg.expirarPorTiempo();
                liberarRecursoAsociado(pg);
                db.registrarTraza("State", "RF-038",
                    "Expiración automática 15 min en " + pg.getIdPago() + " -> liberó " + pg.getIdRecursoAsociado() + ".");
            }
        }
        for (Pedido ped : db.pedidos) {
            if ("pendiente".equals(ped.getEstado()) && ahora >= ped.getExpiraReservaStockAtMs()) {
                // Si el stock reservado temporalmente superó los 5 min sin confirmarse (RF-030)
                ped.setEstado("liberado");
                for (Pedido.Linea l : ped.getLineas()) {
                    db.productos.stream()
                        .filter(p -> p.getId().equals(l.getIdProducto()))
                        .findFirst()
                        .ifPresent(p -> p.liberarReservaTemporal(l.getCantidad()));
                }
                db.registrarTraza("Stock", "RF-030",
                    "Reserva temporal de 5 min vencida en " + ped.getId() + ": stock devuelto.");
            }
        }
    }

    private void confirmarRecursoAsociado(Pago pago) {
        if ("RESERVA".equals(pago.getTipoRecurso())) {
            db.reservas.stream()
                .filter(r -> r.getId().equals(pago.getIdRecursoAsociado()))
                .findFirst()
                .ifPresent(r -> r.setEstado("confirmada"));
        } else if ("PEDIDO".equals(pago.getTipoRecurso())) {
            db.pedidos.stream()
                .filter(p -> p.getId().equals(pago.getIdRecursoAsociado()))
                .findFirst()
                .ifPresent(ped -> {
                    ped.setEstado("confirmado");
                    for (Pedido.Linea l : ped.getLineas()) {
                        db.productos.stream()
                            .filter(pr -> pr.getId().equals(l.getIdProducto()))
                            .findFirst()
                            .ifPresent(pr -> pr.confirmarDescuento(l.getCantidad()));
                    }
                });
        }
    }

    private void liberarRecursoAsociado(Pago pago) {
        if ("RESERVA".equals(pago.getTipoRecurso())) {
            db.reservas.stream()
                .filter(r -> r.getId().equals(pago.getIdRecursoAsociado()))
                .findFirst()
                .ifPresent(r -> r.setEstado("liberada"));
        } else if ("PEDIDO".equals(pago.getTipoRecurso())) {
            db.pedidos.stream()
                .filter(p -> p.getId().equals(pago.getIdRecursoAsociado()))
                .findFirst()
                .ifPresent(ped -> {
                    if (!"liberado".equals(ped.getEstado())) {
                        ped.setEstado("liberado");
                        for (Pedido.Linea l : ped.getLineas()) {
                            db.productos.stream()
                                .filter(pr -> pr.getId().equals(l.getIdProducto()))
                                .findFirst()
                                .ifPresent(pr -> pr.liberarReservaTemporal(l.getCantidad()));
                        }
                    }
                });
        }
    }

    private Reserva buscarReservaActiva(String idCancha, String fecha, int horaInicio) {
        for (Reserva r : db.reservas) {
            if (r.getIdCancha().equals(idCancha) && r.getFecha().equals(fecha)
                    && r.getHoraInicio() == horaInicio && r.ocupaHorario()) {
                return r;
            }
        }
        return null;
    }

    private Pago buscarPago(String idPago) {
        return db.pagos.stream()
            .filter(p -> p.getIdPago().equals(idPago))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Pago no encontrado: " + idPago));
    }

    private void exigirAutenticado(Usuario actor) {
        if (actor == null) throw new SecurityException("Debes iniciar sesión para realizar esta operación.");
    }

    private void exigirRol(Usuario actor, String... rolesPermitidos) {
        exigirAutenticado(actor);
        for (String r : rolesPermitidos) {
            if (r.equalsIgnoreCase(actor.getRol())) return;
        }
        throw new SecurityException("Acceso denegado para el rol " + actor.getRol() + ".");
    }
}
