package observer;

/**
 * Entidad de dominio Producto utilizada por MonitorStockMinimo (RF-011).
 */
public class Producto {
    private final String codigo;
    private final String nombre;
    private int stockActual;
    private final int stockMinimo;

    public Producto(String codigo, String nombre, int stockActual, int stockMinimo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
    }

    public void descontarStock(int cantidad) {
        this.stockActual = Math.max(0, this.stockActual - cantidad);
    }

    public boolean bajoStockMinimo() {
        return stockActual <= stockMinimo;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public int getStockActual() { return stockActual; }
    public int getStockMinimo() { return stockMinimo; }
}
