package modelo.composite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * [PATRON COMPOSITE - Participante: Composite (Compuesto)]
 *
 * Agrupa componentes de evaluacion (hojas u otros compuestos) para modelar
 * un Parcial (1ro, 2do o 3ro) o el Consolidado Semestral completo.
 * Delega recursivamente calcularNota() y generarDetalle() a sus hijos.
 */
public class EvaluacionCompuesta implements ComponenteEvaluacion {
    private final String nombre;
    private final double peso;
    private final List<ComponenteEvaluacion> componentes;

    public EvaluacionCompuesta(String nombre, double peso) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la evaluacion compuesta no puede estar vacio.");
        }
        if (peso <= 0.0) {
            throw new IllegalArgumentException("El peso de la evaluacion compuesta debe ser mayor que cero.");
        }
        this.nombre = nombre.trim();
        this.peso = peso;
        this.componentes = new ArrayList<>();
    }

    public void agregar(ComponenteEvaluacion componente) {
        if (componente == null) {
            throw new IllegalArgumentException("No se puede agregar un componente nulo.");
        }
        if (componente == this) {
            throw new IllegalArgumentException("Una evaluacion no puede contenerse a si misma.");
        }
        componentes.add(componente);
    }

    public void eliminar(ComponenteEvaluacion componente) {
        componentes.remove(componente);
    }

    public void limpiar() {
        componentes.clear();
    }

    public boolean estaVacia() {
        return componentes.isEmpty();
    }

    public List<ComponenteEvaluacion> getComponentes() {
        return Collections.unmodifiableList(componentes);
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public double calcularNota() {
        if (componentes.isEmpty()) {
            return 0.0;
        }
        double sumaPonderada = 0.0;
        double sumaPesos = 0.0;
        for (ComponenteEvaluacion componente : componentes) {
            sumaPonderada += componente.calcularNota() * componente.getPeso();
            sumaPesos += componente.getPeso();
        }
        if (sumaPesos <= 0.0) {
            return 0.0;
        }
        return sumaPonderada / sumaPesos;
    }

    @Override
    public double getPeso() {
        return peso;
    }

    @Override
    public boolean esCompuesto() {
        return true;
    }

    @Override
    public String generarDetalle(int nivel) {
        String indentacion = "  ".repeat(Math.max(0, nivel));
        StringBuilder sb = new StringBuilder();
        if (componentes.isEmpty()) {
            sb.append(String.format(Locale.US, "%s+ %s: [Sin calificaciones]", indentacion, nombre));
            return sb.toString();
        }
        sb.append(String.format(Locale.US, "%s+ %s: %.2f/20 (peso: %.2f)", indentacion, nombre, calcularNota(), peso));
        for (ComponenteEvaluacion hijo : componentes) {
            sb.append('\n').append(hijo.generarDetalle(nivel + 1));
        }
        return sb.toString();
    }
}

