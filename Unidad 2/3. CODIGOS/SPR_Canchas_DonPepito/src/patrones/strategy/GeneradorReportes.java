package patrones.strategy;

import java.time.LocalDate;
import java.util.List;

/**
 * Contexto del patrón Strategy para generar y exportar los 4 reportes de RF-044.
 */
public class GeneradorReportes {
    private EstrategiaExportacion estrategiaExportacion;

    public GeneradorReportes(EstrategiaExportacion estrategiaExportacion) {
        this.estrategiaExportacion = estrategiaExportacion;
    }

    public void establecerEstrategia(EstrategiaExportacion estrategiaExportacion) {
        this.estrategiaExportacion = estrategiaExportacion;
    }

    public EstrategiaExportacion getEstrategiaExportacion() {
        return estrategiaExportacion;
    }

    public DatosReporte construirDatos(TipoReporte tipo, LocalDate inicio, LocalDate fin,
                                       String metodoPago, List<String> filas,
                                       double confirmadosTienda, double confirmadosCanchas,
                                       double devoluciones) {
        double neto = (tipo == TipoReporte.INGRESOS)
            ? calcularIngresosNetos(confirmadosTienda, confirmadosCanchas, devoluciones)
            : 0.0;
        return new DatosReporte(
            tipo, inicio, fin, metodoPago, filas,
            confirmadosTienda, confirmadosCanchas, devoluciones, neto
        );
    }

    public byte[] generarYExportar(DatosReporte datos) {
        return estrategiaExportacion.exportar(datos);
    }

    private double calcularIngresosNetos(double confirmadosTienda, double confirmadosCanchas,
                                         double devoluciones) {
        return Math.max(0.0, Math.round(((confirmadosTienda + confirmadosCanchas) - devoluciones) * 100.0) / 100.0);
    }
}
