package strategy;

/**
 * Estrategia concreta para exportación a documento PDF (RF-044-2).
 */
public class ExportacionPDFStrategy implements EstrategiaExportacion {

    @Override
    public String exportar(DatosReporte datos) {
        StringBuilder doc = new StringBuilder();
        doc.append("[PDF] Reporte de ").append(datos.getTipoReporte())
           .append(" | Periodo: ").append(datos.getFechaInicio()).append(" a ").append(datos.getFechaFin())
           .append(" | Metodo: ").append(datos.getFiltroMetodoPago()).append("\n");
        for (String fila : datos.getFilas()) {
            doc.append("  * ").append(fila).append("\n");
        }
        if (datos.getTipoReporte() == TipoReporte.INGRESOS) {
            doc.append(String.format("  Tienda: $%.2f | Canchas: $%.2f | Neto: $%.2f",
                datos.getTotalTienda(), datos.getTotalCanchas(), datos.getTotalNeto()));
        }
        return doc.toString();
    }

    @Override
    public String obtenerFormato() { return "PDF"; }
}
