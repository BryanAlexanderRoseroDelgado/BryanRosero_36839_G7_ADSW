package servidor;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import modelo.Producto;
import modelo.Usuario;
import servicio.SistemaSPR;
import util.JsonUtil;

/**
 * Servidor HTTP embebido (Java 21) que expone la API REST del proyecto SPR + GI
 * y sirve la interfaz web desde web/.
 */
public class ApiServer {
    private final SistemaSPR spr;
    private final Path webDir;
    private final int port;
    private HttpServer server;

    public ApiServer(SistemaSPR spr, Path webDir, int port) {
        this.spr = spr;
        this.webDir = webDir;
        this.port = port;
    }

    public void iniciar() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newFixedThreadPool(8));

        server.createContext("/api/login", ex -> handleJson(ex, "POST", (req, user) ->
            spr.login(JsonUtil.str(req, "correo"), JsonUtil.str(req, "password"))));

        server.createContext("/api/register", ex -> handleJson(ex, "POST", (req, user) ->
            spr.registrarCliente(JsonUtil.str(req, "nombre"), JsonUtil.str(req, "correo"), JsonUtil.str(req, "password"))));

        server.createContext("/api/me", ex -> handleJson(ex, "GET", (req, user) -> {
            if (user == null) throw new SecurityException("Sesión no iniciada.");
            return Map.of("usuario", user.toPublicMap());
        }));

        server.createContext("/api/productos", ex -> {
            if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
                handleJson(ex, "GET", (req, user) -> {
                    Map<String, String> q = queryParams(ex);
                    int page = 1;
                    try { page = Integer.parseInt(q.getOrDefault("page", "1")); } catch (NumberFormatException ignored) {}
                    return spr.consultarProductosPaginados(q.get("q"), q.get("categoria"), page);
                });
            } else {
                handleJson(ex, "POST", (req, user) -> {
                    Producto creado = spr.registrarProducto(
                        user,
                        JsonUtil.str(req, "nombre"),
                        JsonUtil.str(req, "categoria"),
                        JsonUtil.num(req, "precio", -1),
                        JsonUtil.integer(req, "stock", -1)
                    );
                    return Map.of("producto", creado.toMap());
                });
            }
        });

        server.createContext("/api/canchas", ex -> handleJson(ex, "GET", (req, user) -> {
            Map<String, String> q = queryParams(ex);
            return spr.consultarDisponibilidadCanchas(q.get("fecha"));
        }));

        server.createContext("/api/reservas", ex -> handleJson(ex, "POST", (req, user) ->
            spr.crearReserva(
                user,
                JsonUtil.str(req, "idCancha"),
                JsonUtil.str(req, "fecha"),
                JsonUtil.integer(req, "horaInicio", -1),
                JsonUtil.str(req, "metodoPago")
            )));

        server.createContext("/api/pedidos", ex -> handleJson(ex, "POST", (req, user) -> {
            Object rawItems = req.get("items");
            List<Map<String, Object>> items = new ArrayList<>();
            if (rawItems instanceof List<?> list) {
                for (Object o : list) {
                    if (o instanceof Map<?, ?> m) {
                        Map<String, Object> item = new LinkedHashMap<>();
                        m.forEach((k, v) -> item.put(String.valueOf(k), v));
                        items.add(item);
                    }
                }
            }
            return spr.crearPedido(user, JsonUtil.str(req, "zonaEntrega"), items, JsonUtil.str(req, "metodoPago"));
        }));

        server.createContext("/api/operaciones", ex -> handleJson(ex, "GET", (req, user) -> {
            if (user == null) throw new SecurityException("Sesión no iniciada.");
            return spr.listarPedidosYPagos(user);
        }));

        server.createContext("/api/pagos/procesar", ex -> handleJson(ex, "POST", (req, user) ->
            spr.procesarPago(
                user,
                JsonUtil.str(req, "idPago"),
                JsonUtil.str(req, "ambienteBanco"),
                JsonUtil.str(req, "tokenTransaccion")
            )));

        server.createContext("/api/pagos/expirar", ex -> handleJson(ex, "POST", (req, user) ->
            spr.simularExpiracionPago(user, JsonUtil.str(req, "idPago"))));

        server.createContext("/api/pagos/reembolsar", ex -> handleJson(ex, "POST", (req, user) ->
            spr.reembolsarPago(user, JsonUtil.str(req, "idPago"))));

        server.createContext("/api/reportes/preview", ex -> handleJson(ex, "GET", (req, user) -> {
            Map<String, String> q = queryParams(ex);
            return spr.vistaPreviaReporte(user, q.get("tipo"), q.get("inicio"), q.get("fin"), q.get("metodo"));
        }));

        server.createContext("/api/reportes/exportar", this::handleExport);
        server.createContext("/", this::handleStatic);

        server.start();
    }

    @FunctionalInterface
    private interface ApiAction {
        Object run(Map<String, Object> body, Usuario user) throws Exception;
    }

    private void handleJson(HttpExchange ex, String expectedMethod, ApiAction action) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            addCors(ex.getResponseHeaders());
            ex.sendResponseHeaders(204, -1);
            ex.close();
            return;
        }
        try {
            if (!expectedMethod.equalsIgnoreCase(ex.getRequestMethod())) {
                sendJson(ex, 405, Map.of("error", "Método no permitido."));
                return;
            }
            String token = extractBearerToken(ex);
            Usuario user = spr.autenticar(token);
            Map<String, Object> reqBody = "POST".equalsIgnoreCase(expectedMethod)
                ? JsonUtil.parseObject(readBody(ex))
                : Map.of();
            Object res = action.run(reqBody, user);
            sendJson(ex, 200, res);
        } catch (SecurityException se) {
            sendJson(ex, 403, Map.of("error", se.getMessage()));
        } catch (IllegalStateException ise) {
            sendJson(ex, 409, Map.of("error", ise.getMessage()));
        } catch (IllegalArgumentException iae) {
            sendJson(ex, 400, Map.of("error", iae.getMessage()));
        } catch (Exception e) {
            sendJson(ex, 500, Map.of("error", "Error interno: " + e.getMessage()));
        }
    }

    private void handleExport(HttpExchange ex) throws IOException {
        try {
            if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
                sendJson(ex, 405, Map.of("error", "Método no permitido."));
                return;
            }
            Map<String, String> q = queryParams(ex);
            String token = q.getOrDefault("token", extractBearerToken(ex));
            Usuario user = spr.autenticar(token);
            SistemaSPR.ExportResult res = spr.exportarReporte(
                user, q.get("tipo"), q.get("formato"), q.get("inicio"), q.get("fin"), q.get("metodo")
            );
            Headers h = ex.getResponseHeaders();
            addCors(h);
            h.set("Content-Type", res.contentType());
            h.set("Content-Disposition", "attachment; filename=\"" + res.filename() + "\"");
            ex.sendResponseHeaders(200, res.bytes().length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(res.bytes());
            }
        } catch (SecurityException se) {
            sendJson(ex, 403, Map.of("error", se.getMessage()));
        } catch (IllegalArgumentException iae) {
            sendJson(ex, 400, Map.of("error", iae.getMessage()));
        } catch (Exception e) {
            sendJson(ex, 500, Map.of("error", "Error al exportar: " + e.getMessage()));
        }
    }

    private void handleStatic(HttpExchange ex) throws IOException {
        String rawPath = ex.getRequestURI().getPath();
        String rel = ("/".equals(rawPath) || rawPath.isBlank()) ? "index.html" : rawPath.replaceFirst("^/+", "");
        Path target = webDir.resolve(rel).normalize();
        if (!target.startsWith(webDir) || !Files.exists(target) || Files.isDirectory(target)) {
            target = webDir.resolve("index.html");
        }
        byte[] bytes = Files.readAllBytes(target);
        Headers h = ex.getResponseHeaders();
        h.set("Content-Type", contentTypeFor(target.getFileName().toString()));
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String contentTypeFor(String name) {
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        if (name.endsWith(".css")) return "text/css; charset=utf-8";
        if (name.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (name.endsWith(".png")) return "image/png";
        if (name.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }

    private void sendJson(HttpExchange ex, int status, Object payload) throws IOException {
        byte[] data = JsonUtil.toJson(payload).getBytes(StandardCharsets.UTF_8);
        Headers h = ex.getResponseHeaders();
        addCors(h);
        h.set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, data.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(data);
        }
    }

    private void addCors(Headers h) {
        h.set("Access-Control-Allow-Origin", "*");
        h.set("Access-Control-Allow-Headers", "Content-Type, Authorization");
        h.set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
    }

    private String extractBearerToken(HttpExchange ex) {
        String auth = ex.getRequestHeaders().getFirst("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring(7).trim();
        }
        return "";
    }

    private String readBody(HttpExchange ex) throws IOException {
        try (InputStream is = ex.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private Map<String, String> queryParams(HttpExchange ex) {
        Map<String, String> map = new LinkedHashMap<>();
        String q = ex.getRequestURI().getRawQuery();
        if (q == null || q.isBlank()) return map;
        for (String pair : q.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                String k = URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
                map.put(k, v);
            }
        }
        return map;
    }
}
