package modelo;

/**
 * Entidad de dominio que representa a un estudiante y su serialización en texto plano.
 */
public class Estudiante {
    private String codigo;
    private String nombres;
    private String apellidos;
    private String correo;

    public Estudiante(String codigo, String nombres, String apellidos, String correo) {
        this.codigo = codigo;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.correo = correo;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    // Formato para guardar en el archivo .txt (4 campos obligatorios)
    public String toLineaTXT() {
        return codigo + "|" + nombres + "|" + apellidos + "|" + correo;
    }

    // Reconstruye un objeto Estudiante desde una línea del .txt
    public static Estudiante fromLineaTXT(String linea) {
        String[] partes = linea.split("\\|");
        if (partes.length < 4) return null;
        return new Estudiante(
            partes[0],
            partes[1],
            partes[2],
            partes[3]
        );
    }
}
