package strategy;

/**
 * Interfaz Strategy del patrón Strategy para exportar cualquiera de los
 * cuatro reportes en formato PDF o Excel (RF-044 / tarea RF-044-2).
 */
public interface EstrategiaExportacion {
    String exportar(DatosReporte datos);
    String obtenerFormato();
}
