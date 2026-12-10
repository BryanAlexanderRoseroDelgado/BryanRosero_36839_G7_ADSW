package modelo;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Producto de la tienda del complejo Canchas Don Pepito (RF-007, RF-010, RF-030).
 */
public class Producto {
    private final String id;
    private final String nombre;
    private final String categoria;
    private final double precio;
    private int stockDisponible;
    private int stockReservadoTemporal;

    public Producto(String id, String nombre, String categoria, double precio, int stockDisponible) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = Math.round(precio * 100.0) / 100.0;
        this.stockDisponible = stockDisponible;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public double getPrecio() { return precio; }
    public int getStockDisponible() { return stockDisponible; }
    public int getStockReservadoTemporal() { return stockReservadoTemporal; }

    public boolean reservarTemporalmente(int cantidad) {
        if (cantidad <= 0 || stockDisponible < cantidad) return false;
        stockDisponible -= cantidad;
        stockReservadoTemporal += cantidad;
        return true;
    }

    public void confirmarDescuento(int cantidad) {
        stockReservadoTemporal = Math.max(0, stockReservadoTemporal - cantidad);
    }

    public void liberarReservaTemporal(int cantidad) {
        int liberado = Math.min(cantidad, stockReservadoTemporal);
        stockReservadoTemporal -= liberado;
        stockDisponible += liberado;
    }

    public void ajustarStockDirecto(int delta) {
        this.stockDisponible = Math.max(0, this.stockDisponible + delta);
    }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("nombre", nombre);
        m.put("categoria", categoria);
        m.put("precio", precio);
        m.put("stockDisponible", stockDisponible);
        m.put("stockReservadoTemporal", stockReservadoTemporal);
        return m;
    }
}
