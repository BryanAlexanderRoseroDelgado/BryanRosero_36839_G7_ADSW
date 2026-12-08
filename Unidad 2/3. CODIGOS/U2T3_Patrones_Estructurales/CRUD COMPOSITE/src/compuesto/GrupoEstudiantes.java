package compuesto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class GrupoEstudiantes implements ComponenteAcademico {
    private final String nombreGrupo;
    private final List<ComponenteAcademico> hijos = new ArrayList<>();

    public GrupoEstudiantes(String nombreGrupo) {
        this.nombreGrupo = nombreGrupo;
    }

    public void agregar(ComponenteAcademico componente) {
        hijos.add(componente);
    }

    public void remover(ComponenteAcademico componente) {
        hijos.remove(componente);
    }

    public void limpiar() {
        hijos.clear();
    }

    @Override
    public String getNombreComponente() {
        return nombreGrupo;
    }

    @Override
    public int contarEstudiantes() {
        int total = 0;
        for (ComponenteAcademico hijo : hijos) {
            total += hijo.contarEstudiantes();
        }
        return total;
    }

    @Override
    public double obtenerPromedio() {
        int totalEstudiantes = contarEstudiantes();
        if (totalEstudiantes == 0) {
            return 0.00;
        }
        double sumaPonderada = 0.0;
        for (ComponenteAcademico hijo : hijos) {
            sumaPonderada += hijo.obtenerPromedio() * hijo.contarEstudiantes();
        }
        return BigDecimal.valueOf(sumaPonderada / totalEstudiantes)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    @Override
    public List<Estudiante> obtenerEstudiantes() {
        List<Estudiante> resultado = new ArrayList<>();
        for (ComponenteAcademico hijo : hijos) {
            resultado.addAll(hijo.obtenerEstudiantes());
        }
        return resultado;
    }
}