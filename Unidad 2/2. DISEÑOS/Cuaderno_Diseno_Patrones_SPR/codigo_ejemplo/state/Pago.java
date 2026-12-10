package state;

/**
 * Contexto del patrón State: inicia en estado "pendiente" (RF-038) y delega
 * las transiciones y liberación de pedido/reserva a su estadoActual.
 */
public class Pago {
    private final String idPago;
    private final String idRecursoAsociado;
    private final String metodoPago;
    private final double monto;
    private String referenciaBanco = "";
    private boolean recursoLiberado;
    private EstadoPago estadoActual;

    public Pago(String idPago, String idRecursoAsociado, String metodoPago, double monto) {
        this.idPago = idPago;
        this.idRecursoAsociado = idRecursoAsociado;
        this.metodoPago = metodoPago;
        this.monto = monto;
        this.estadoActual = new EstadoPagoPendiente();
    }

    public void cambiarEstado(EstadoPago nuevoEstado) {
        this.estadoActual = nuevoEstado;
    }

    public void confirmar(boolean validadoBancariamente, String referenciaBanco) {
        estadoActual.confirmar(this, validadoBancariamente, referenciaBanco);
    }

    public void rechazar(String motivo) {
        estadoActual.rechazar(this, motivo);
    }

    public void expirarPorTiempo() {
        estadoActual.expirarPorTiempo(this);
    }

    public void reembolsar() {
        estadoActual.reembolsar(this);
    }

    public String obtenerNombreEstado() { return estadoActual.nombreEstado(); }
    public String getIdPago() { return idPago; }
    public String getIdRecursoAsociado() { return idRecursoAsociado; }
    public String getMetodoPago() { return metodoPago; }
    public double getMonto() { return monto; }
    public String getReferenciaBanco() { return referenciaBanco; }
    public boolean isRecursoLiberado() { return recursoLiberado; }

    public void registrarReferenciaBanco(String referencia) { this.referenciaBanco = referencia; }
    public void liberarRecursoAsociado() { this.recursoLiberado = true; }
}
