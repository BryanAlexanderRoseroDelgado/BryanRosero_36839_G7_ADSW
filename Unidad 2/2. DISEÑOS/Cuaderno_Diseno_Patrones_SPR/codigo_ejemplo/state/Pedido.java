package state;

/**
 * Contexto del patrón State: delega las transiciones de ciclo de vida
 * a su estadoActual, evitando condicionales if/else rígidos (RF-034, RF-035, RF-037).
 */
public class Pedido {
    private final String idPedido;
    private final String ubicacionEntrega;
    private final boolean pagoAsociado;
    private boolean stockLiberado;
    private boolean reembolsoSolicitado;
    private String horaDespacho;
    private EstadoPedido estadoActual;

    public Pedido(String idPedido, String ubicacionEntrega, boolean pagoAsociado) {
        this.idPedido = idPedido;
        this.ubicacionEntrega = ubicacionEntrega;
        this.pagoAsociado = pagoAsociado;
        this.estadoActual = new EstadoPendiente();
    }

    public void cambiarEstado(EstadoPedido nuevoEstado) {
        this.estadoActual = nuevoEstado;
    }

    public void preparar() { estadoActual.preparar(this); }
    public void despachar() { estadoActual.despachar(this); }
    public void entregar() { estadoActual.entregar(this); }
    public void cancelar() { estadoActual.cancelar(this); }

    public String obtenerNombreEstado() { return estadoActual.nombreEstado(); }
    public String getIdPedido() { return idPedido; }
    public String getUbicacionEntrega() { return ubicacionEntrega; }
    public boolean isPagoAsociado() { return pagoAsociado; }
    public boolean isStockLiberado() { return stockLiberado; }
    public boolean isReembolsoSolicitado() { return reembolsoSolicitado; }
    public String getHoraDespacho() { return horaDespacho; }

    public void marcarStockLiberado() { this.stockLiberado = true; }
    public void marcarReembolsoSolicitado() { this.reembolsoSolicitado = true; }
    public void registrarHoraDespacho(String horaDespacho) { this.horaDespacho = horaDespacho; }
}
