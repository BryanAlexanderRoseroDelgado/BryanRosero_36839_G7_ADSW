package patrones.adapter;

/**
 * Client del patrón Adapter: depende únicamente de ServicioBancario (RF-040).
 */
public class GestorPagoTransferencia {
    private ServicioBancario servicioBancario;

    public GestorPagoTransferencia(ServicioBancario servicioBancario) {
        this.servicioBancario = servicioBancario;
    }

    public void setServicioBancario(ServicioBancario servicioBancario) {
        this.servicioBancario = servicioBancario;
    }

    public ServicioBancario getServicioBancario() { return servicioBancario; }

    public RespuestaBancaria validarTransferencia(String tokenTransaccion, double monto) {
        return servicioBancario.verificarTransferencia(tokenTransaccion, monto);
    }
}
