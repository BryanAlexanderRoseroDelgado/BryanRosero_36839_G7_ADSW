package compuesto;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class Estudiante implements ComponenteAcademico {
    private String codigo;
    private String nombres;
    private String apellidos;
    private String correo;
    private double parcial1;
    private double parcial2;
    private double parcial3;
    private double promedio;
    private String estado;

    public Estudiante(String codigo, String nombres, String apellidos, String correo,
                      double parcial1, double parcial2, double parcial3,
                      double promedio, String estado) {
        this.codigo = codigo;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.correo = correo;
        this.parcial1 = parcial1;
        this.parcial2 = parcial2;
        this.parcial3 = parcial3;
        this.promedio = promedio;
        this.estado = estado;
    }

    // Métodos del contrato Composite (como Hoja / Leaf)
    @Override
    public String getNombreComponente() {
        return codigo + " - " + nombres + " " + apellidos;
    }

    @Override
    public double obtenerPromedio() {
        return this.promedio;
    }

    @Override
    public int contarEstudiantes() {
        return 1;
    }

    @Override
    public List<Estudiante> obtenerEstudiantes() {
        return Collections.singletonList(this);
    }

    // Getters y Setters estándar
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public double getParcial1() { return parcial1; }
    public void setParcial1(double parcial1) { this.parcial1 = parcial1; }

    public double getParcial2() { return parcial2; }
    public void setParcial2(double parcial2) { this.parcial2 = parcial2; }

    public double getParcial3() { return parcial3; }
    public void setParcial3(double parcial3) { this.parcial3 = parcial3; }

    public double getPromedio() { return promedio; }
    public void setPromedio(double promedio) { this.promedio = promedio; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String toLineaTXT() {
        return String.format(Locale.US, "%s|%s|%s|%s|%.2f|%.2f|%.2f|%.2f|%s",
                codigo, nombres, apellidos, correo,
                parcial1, parcial2, parcial3, promedio, estado);
    }

    public static Estudiante fromLineaTXT(String linea) {
        String[] p = linea.split("\\|");
        if (p.length != 9) return null;
        return new Estudiante(
                p[0],
                p[1],
                p[2],
                p[3],
                Double.parseDouble(p[4]),
                Double.parseDouble(p[5]),
                Double.parseDouble(p[6]),
                Double.parseDouble(p[7]),
                p[8]
        );
    }
}