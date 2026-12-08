package comando;

/**
 * [Patrón Command - Interfaz Command]
 * Define un único método ejecutar() que encapsula cualquier acción del CRUD
 * como un objeto independiente de la interfaz gráfica.
 */
public interface Comando {
    void ejecutar();
}