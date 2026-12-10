package patrones.strategy;

/**
 * Interfaz Strategy para exportación de reportes a PDF o Excel (RF-044 / RF-044-2).
 */
public interface EstrategiaExportacion {
    byte[] exportar(DatosReporte datos);
    String obtenerContentType();
    String obtenerExtension();
    String nombreEstrategia();
}
