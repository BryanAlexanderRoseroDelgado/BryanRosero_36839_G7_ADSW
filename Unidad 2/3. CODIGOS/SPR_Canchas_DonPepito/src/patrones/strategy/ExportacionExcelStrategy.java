package patrones.strategy;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Estrategia concreta que exporta reportes tabulares compatibles con Microsoft Excel
 * (CSV con BOM UTF-8 y delimitador ';') según RF-044-2.
 */
public class ExportacionExcelStrategy implements EstrategiaExportacion {

    @Override
    public byte[] exportar(DatosReporte datos) {
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF'); // BOM UTF-8 para apertura limpia en Excel
        sb.append("SISTEMA;Canchas Don Pepito - SPR + GI\n");
        sb.append("REPORTE;").append(datos.getTipoReporte()).append("\n");
        sb.append("DESDE;").append(datos.getFechaInicio()).append(";HASTA;").append(datos.getFechaFin()).append("\n");
        sb.append("FILTRO_METODO_PAGO;").append(datos.getFiltroMetodoPago()).append("\n\n");
        sb.append("NRO;DETALLE\n");
        for (int i = 0; i < datos.getFilas().size(); i++) {
            sb.append(i + 1).append(";").append(datos.getFilas().get(i).replace(";", ",")).append("\n");
        }
        if (datos.getTipoReporte() == TipoReporte.INGRESOS) {
            sb.append("\nRESUMEN INGRESOS\n");
            sb.append(String.format(Locale.US, "Tienda Confirmados;%.2f\n", datos.getTotalTienda()));
            sb.append(String.format(Locale.US, "Canchas Confirmados;%.2f\n", datos.getTotalCanchas()));
            sb.append(String.format(Locale.US, "Devoluciones;-%.2f\n", datos.getTotalDevoluciones()));
            sb.append(String.format(Locale.US, "TOTAL NETO;%.2f\n", datos.getTotalNeto()));
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String obtenerContentType() { return "text/csv; charset=utf-8"; }

    @Override
    public String obtenerExtension() { return "csv"; }

    @Override
    public String nombreEstrategia() { return "ExportacionExcelStrategy"; }
}
