package modelo;

import patron.EstadoEstudiante;

public class Estudiante {
    private String id;
    private String apellidos;
    private String nombres;
    private String email;
    private double notaP1;
    private double notaP2;
    private double notaP3;
    private EstadoEstudiante estado;

    public Estudiante(String id, String apellidos, String nombres, String email, EstadoEstudiante estadoInicial) {
        if (id == null || id.trim().isEmpty()) throw new IllegalArgumentException("ID obligatorio.");
        if (apellidos == null || apellidos.trim().isEmpty()) throw new IllegalArgumentException("Apellidos obligatorios.");
        if (nombres == null || nombres.trim().isEmpty()) throw new IllegalArgumentException("Nombres obligatorios.");
        String correo = email == null ? "" : email.trim();
        if (correo.isEmpty() || !correo.equals(correo.toLowerCase()) || correo.contains(" ")
                || !correo.endsWith("@espe.edu.ec") || correo.indexOf('@') <= 0
                || correo.indexOf('@') != correo.lastIndexOf('@')) {
            throw new IllegalArgumentException("Email invalido (debe estar en minusculas y terminar en @espe.edu.ec).");
        }
        this.id = id.trim();
        this.apellidos = apellidos.trim();
        this.nombres = nombres.trim();
        this.email = correo;
        this.estado = estadoInicial;
    }

    public void registrarNota(double p1, double p2, double p3) {
        if (p1 < 0 || p1 > 20 || p2 < 0 || p2 > 20 || p3 < 0 || p3 > 20) {
            throw new IllegalArgumentException("Nota fuera de rango (0 a 20).");
        }
        this.notaP1 = p1;
        this.notaP2 = p2;
        this.notaP3 = p3;
        evaluar();
    }

    public double calcularPromedio() {
        return Math.round(((notaP1 + notaP2 + notaP3) / 3.0) * 100.0) / 100.0;
    }

    public boolean alcanzaMinimo() {
        return calcularPromedio() >= 14.0;
    }

    public void evaluar() {
        estado.evaluar(this);
    }

    public void cambiarEstado(EstadoEstudiante nuevoEstado) {
        this.estado = nuevoEstado;
    }

    public String obtenerResultado() {
        return estado.obtenerResultado();
    }

    public String getId() { return id; }
    public String getApellidos() { return apellidos; }
    public String getNombres() { return nombres; }
    public String getEmail() { return email; }
    public double getNotaP1() { return notaP1; }
    public double getNotaP2() { return notaP2; }
    public double getNotaP3() { return notaP3; }
    public EstadoEstudiante getEstado() { return estado; }
}
