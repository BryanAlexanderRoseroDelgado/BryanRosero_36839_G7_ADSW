package modelo.composite;

import java.util.Locale;

/**
 * [PATRON COMPOSITE - Participante: Leaf (Hoja)]
 *
 * Representa una calificacion individual (por ejemplo: Taller 1, Prueba Parcial,
 * Examen o Nota Directa de Parcial) sin subcomponentes hijos.
 * Todas las notas se validan en la escala institucional [0.0, 20.0].
 */
public class ActividadEvaluada implements ComponenteEvaluacion {
    public static final double NOTA_MINIMA = 0.0;
    public static final double NOTA_MAXIMA = 20.0;

    private final String nombre;
    private double nota;
    private double peso;

    public ActividadEvaluada(String nombre, double nota, double peso) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la actividad evaluada no puede estar vacio.");
        }
        validarNota(nota);
        if (peso <= 0.0) {
            throw new IllegalArgumentException("El peso de la actividad debe ser mayor que cero.");
        }
        this.nombre = nombre.trim();
        this.nota = nota;
        this.peso = peso;
    }

    public static void validarNota(double nota) {
        if (Double.isNaN(nota) || Double.isInfinite(nota) || nota < NOTA_MINIMA || nota > NOTA_MAXIMA) {
            throw new IllegalArgumentException(
                String.format(Locale.US, "La nota debe estar entre %.2f y %.2f.", NOTA_MINIMA, NOTA_MAXIMA)
            );
        }
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public double calcularNota() {
        return nota;
    }

    public void setNota(double nota) {
        validarNota(nota);
        this.nota = nota;
    }

    @Override
    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (peso <= 0.0) {
            throw new IllegalArgumentException("El peso debe ser mayor que cero.");
        }
        this.peso = peso;
    }

    @Override
    public boolean esCompuesto() {
        return false;
    }

    @Override
    public String generarDetalle(int nivel) {
        String indentacion = "  ".repeat(Math.max(0, nivel));
        return String.format(Locale.US, "%s- %s: %.2f/20 (peso: %.2f)", indentacion, nombre, nota, peso);
    }
}

