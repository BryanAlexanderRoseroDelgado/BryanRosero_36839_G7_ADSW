package strategy;

import java.time.LocalDate;
import java.util.List;

/**
 * Contexto del patrón Strategy: genera los 4 reportes independientes y
 * delega la exportación a PDF o Excel sin condicionales if/else (RF-044).
 */
public class GeneradorReportes {
    private EstrategiaExportacion estrategiaExportacion;

    public GeneradorReportes(EstrategiaExportacion estrategiaExportacion) {
        this.estrategiaExportacion = estrategiaExportacion;
    }

    public void establecerEstrategia(EstrategiaExportacion estrategiaExportacion) {
        this.estrategiaExportacion = estrategiaExportacion;
    }

    public String generarYExportar(TipoReporte tipo, LocalDate inicio, LocalDate fin,
                                   String metodoPago, List<String> filas,
                                   double confirmadosTienda, double confirmadosCanchas,
                                   double devoluciones) {
        double neto = (tipo == TipoReporte.INGRESOS)
            ? calcularIngresosNetos(confirmadosTienda, confirmadosCanchas, devoluciones)
            : 0.0;
        DatosReporte datos = new DatosReporte(
            tipo, inicio, fin, metodoPago, filas, confirmadosTienda, confirmadosCanchas, neto
        );
        return estrategiaExportacion.exportar(datos);
    }

    private double calcularIngresosNetos(double confirmadosTienda, double confirmadosCanchas,
                                         double devoluciones) {
        // Regla RF-044: suma de pagos confirmados menos devoluciones del periodo
        return Math.max(0.0, (confirmadosTienda + confirmadosCanchas) - devoluciones);
    }
}
