package strategy;

/**
 * Estrategia concreta para exportación tabular a Excel (RF-044-2).
 */
public class ExportacionExcelStrategy implements EstrategiaExportacion {

    @Override
    public String exportar(DatosReporte datos) {
        StringBuilder hoja = new StringBuilder();
        hoja.append("TIPO;INICIO;FIN;METODO;TIENDA;CANCHAS;NETO\n");
        hoja.append(String.format("%s;%s;%s;%s;%.2f;%.2f;%.2f\n",
            datos.getTipoReporte(), datos.getFechaInicio(), datos.getFechaFin(),
            datos.getFiltroMetodoPago(), datos.getTotalTienda(),
            datos.getTotalCanchas(), datos.getTotalNeto()));
        for (String fila : datos.getFilas()) {
            hoja.append("DETALLE;").append(fila).append("\n");
        }
        return hoja.toString();
    }

    @Override
    public String obtenerFormato() { return "XLSX"; }
}
