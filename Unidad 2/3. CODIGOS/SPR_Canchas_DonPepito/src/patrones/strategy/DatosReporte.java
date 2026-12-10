package patrones.strategy;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Datos filtrados para los 4 reportes de RF-044 con rango máximo de 1 mes.
 */
public class DatosReporte {
    private final TipoReporte tipoReporte;
    private final LocalDate fechaInicio;
    private final LocalDate fechaFin;
    private final String filtroMetodoPago;
    private final List<String> filas;
    private final double totalTienda;
    private final double totalCanchas;
    private final double totalDevoluciones;
    private final double totalNeto;

    public DatosReporte(TipoReporte tipoReporte, LocalDate fechaInicio, LocalDate fechaFin,
                        String filtroMetodoPago, List<String> filas,
                        double totalTienda, double totalCanchas, double totalDevoluciones, double totalNeto) {
        this.tipoReporte = tipoReporte;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.filtroMetodoPago = filtroMetodoPago;
        this.filas = List.copyOf(filas);
        this.totalTienda = totalTienda;
        this.totalCanchas = totalCanchas;
        this.totalDevoluciones = totalDevoluciones;
        this.totalNeto = totalNeto;
        validarRangoMaximoUnMes();
    }

    public void validarRangoMaximoUnMes() {
        if (fechaInicio == null || fechaFin == null || fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("Rango de fechas inválido.");
        }
        if (ChronoUnit.DAYS.between(fechaInicio, fechaFin) > 31) {
            throw new IllegalArgumentException("RF-044: el rango de fechas no puede superar 1 mes (31 días).");
        }
    }

    public TipoReporte getTipoReporte() { return tipoReporte; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public String getFiltroMetodoPago() { return filtroMetodoPago; }
    public List<String> getFilas() { return filas; }
    public double getTotalTienda() { return totalTienda; }
    public double getTotalCanchas() { return totalCanchas; }
    public double getTotalDevoluciones() { return totalDevoluciones; }
    public double getTotalNeto() { return totalNeto; }
}
