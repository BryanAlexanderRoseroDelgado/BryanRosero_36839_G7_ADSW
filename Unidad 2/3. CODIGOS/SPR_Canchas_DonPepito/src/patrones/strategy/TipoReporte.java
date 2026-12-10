package patrones.strategy;

/**
 * Los 4 reportes independientes definidos en RF-044 del Backlog.
 */
public enum TipoReporte {
    PRODUCTOS,
    PEDIDOS,
    RESERVAS,
    INGRESOS;

    public static TipoReporte desdeTexto(String texto) {
        if (texto == null) return INGRESOS;
        return switch (texto.trim().toUpperCase()) {
            case "PRODUCTOS" -> PRODUCTOS;
            case "PEDIDOS" -> PEDIDOS;
            case "RESERVAS" -> RESERVAS;
            default -> INGRESOS;
        };
    }
}
