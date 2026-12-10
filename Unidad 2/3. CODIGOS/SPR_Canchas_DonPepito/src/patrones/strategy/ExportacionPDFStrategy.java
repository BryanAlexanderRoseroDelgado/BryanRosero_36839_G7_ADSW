package patrones.strategy;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Estrategia concreta que genera un archivo PDF binario válido (%PDF-1.4)
 * sin depender de librerías externas (RF-044-2).
 */
public class ExportacionPDFStrategy implements EstrategiaExportacion {

    @Override
    public byte[] exportar(DatosReporte datos) {
        List<String> lineas = new ArrayList<>();
        lineas.add("CANCHAS DON PEPITO - SISTEMA SPR + GI");
        lineas.add("REPORTE OFICIAL: " + datos.getTipoReporte() + " (RF-044)");
        lineas.add("Periodo: " + datos.getFechaInicio() + " al " + datos.getFechaFin()
            + " | Metodo de pago: " + datos.getFiltroMetodoPago());
        lineas.add("----------------------------------------------------------------------");
        if (datos.getFilas().isEmpty()) {
            lineas.add("Sin registros para los filtros seleccionados.");
        } else {
            int max = Math.min(datos.getFilas().size(), 34);
            for (int i = 0; i < max; i++) {
                lineas.add((i + 1) + ". " + sanitizarPdf(datos.getFilas().get(i)));
            }
        }
        if (datos.getTipoReporte() == TipoReporte.INGRESOS) {
            lineas.add("----------------------------------------------------------------------");
            lineas.add(String.format(Locale.US, "Ingresos Tienda (confirmados): $%.2f", datos.getTotalTienda()));
            lineas.add(String.format(Locale.US, "Ingresos Canchas (confirmados): $%.2f", datos.getTotalCanchas()));
            lineas.add(String.format(Locale.US, "Devoluciones (reembolsados):   -$%.2f", datos.getTotalDevoluciones()));
            lineas.add(String.format(Locale.US, "TOTAL INGRESO NETO DEL PERIODO: $%.2f", datos.getTotalNeto()));
        }

        return construirPdfMinimo(lineas);
    }

    private byte[] construirPdfMinimo(List<String> lineas) {
        StringBuilder stream = new StringBuilder();
        stream.append("BT\n/F1 11 Tf\n50 750 Td\n15 TL\n");
        for (int i = 0; i < lineas.size(); i++) {
            String txt = escaparPdf(lineas.get(i));
            if (i == 0) {
                stream.append("/F2 13 Tf (").append(txt).append(") Tj T* /F1 10 Tf\n");
            } else {
                stream.append("(").append(txt).append(") Tj T*\n");
            }
        }
        stream.append("ET\n");
        byte[] streamBytes = stream.toString().getBytes(StandardCharsets.ISO_8859_1);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        escribir(out, "%PDF-1.4\n");

        offsets.add(out.size());
        escribir(out, "1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n");

        offsets.add(out.size());
        escribir(out, "2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n");

        offsets.add(out.size());
        escribir(out, "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] "
            + "/Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> /Contents 6 0 R >> endobj\n");

        offsets.add(out.size());
        escribir(out, "4 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >> endobj\n");

        offsets.add(out.size());
        escribir(out, "5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >> endobj\n");

        offsets.add(out.size());
        escribir(out, "6 0 obj << /Length " + streamBytes.length + " >> stream\n");
        out.writeBytes(streamBytes);
        escribir(out, "endstream endobj\n");

        int xrefPos = out.size();
        escribir(out, "xref\n0 7\n0000000000 65535 f \n");
        for (int off : offsets) {
            escribir(out, String.format("%010d 00000 n \n", off));
        }
        escribir(out, "trailer << /Size 7 /Root 1 0 R >>\nstartxref\n" + xrefPos + "\n%%EOF");
        return out.toByteArray();
    }

    private void escribir(ByteArrayOutputStream out, String s) {
        out.writeBytes(s.getBytes(StandardCharsets.ISO_8859_1));
    }

    private String sanitizarPdf(String s) {
        return s.replace("→", "->").replace("≤", "<=");
    }

    private String escaparPdf(String s) {
        return sanitizarPdf(s).replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    @Override
    public String obtenerContentType() { return "application/pdf"; }

    @Override
    public String obtenerExtension() { return "pdf"; }

    @Override
    public String nombreEstrategia() { return "ExportacionPDFStrategy"; }
}
