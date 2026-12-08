package modelo.iterator;

import modelo.Estudiante;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * [PATRON ITERATOR - Participante: ConcreteAggregate + ConcreteIterators]
 *
 * Encapsula la coleccion de estudiantes y ofrece recorridos especializados:
 * secuencial (todos), filtrado por resultado (APROBADO / NO APROBADO) y
 * ranking descendente por promedio.
 */
public class CatalogoEstudiantes implements ColeccionEstudiantes {
    private final List<Estudiante> estudiantes;

    public CatalogoEstudiantes(List<Estudiante> estudiantes) {
        this.estudiantes = estudiantes == null ? new ArrayList<>() : new ArrayList<>(estudiantes);
    }

    @Override
    public IteradorEstudiantes crearIteradorTodos() {
        return new IteradorSecuencial(estudiantes);
    }

    @Override
    public IteradorEstudiantes crearIteradorPorResultado(String resultado) {
        return new IteradorPorResultado(estudiantes, resultado);
    }

    @Override
    public IteradorEstudiantes crearIteradorRanking() {
        return new IteradorRanking(estudiantes);
    }

    @Override
    public int getTotal() {
        return estudiantes.size();
    }

    private static class IteradorSecuencial implements IteradorEstudiantes {
        private final List<Estudiante> datos;
        private int posicion = 0;

        IteradorSecuencial(List<Estudiante> datos) {
            this.datos = datos;
        }

        @Override
        public boolean tieneSiguiente() {
            return posicion < datos.size();
        }

        @Override
        public Estudiante siguiente() {
            if (!tieneSiguiente()) {
                throw new NoSuchElementException("No hay mas estudiantes.");
            }
            return datos.get(posicion++);
        }

        @Override
        public void reiniciar() {
            posicion = 0;
        }
    }

    private static class IteradorPorResultado implements IteradorEstudiantes {
        private final List<Estudiante> datos;
        private final String resultadoBuscado;
        private int posicion = 0;

        IteradorPorResultado(List<Estudiante> datos, String resultadoBuscado) {
            this.datos = datos;
            this.resultadoBuscado = resultadoBuscado == null ? "" : resultadoBuscado.trim();
            avanzarValido();
        }

        private void avanzarValido() {
            while (posicion < datos.size()
                    && !datos.get(posicion).getResultado().equalsIgnoreCase(resultadoBuscado)) {
                posicion++;
            }
        }

        @Override
        public boolean tieneSiguiente() {
            return posicion < datos.size();
        }

        @Override
        public Estudiante siguiente() {
            if (!tieneSiguiente()) {
                throw new NoSuchElementException("No hay mas estudiantes con resultado " + resultadoBuscado + ".");
            }
            Estudiante actual = datos.get(posicion++);
            avanzarValido();
            return actual;
        }

        @Override
        public void reiniciar() {
            posicion = 0;
            avanzarValido();
        }
    }

    private static class IteradorRanking implements IteradorEstudiantes {
        private final List<Estudiante> ordenados;
        private int posicion = 0;

        IteradorRanking(List<Estudiante> datos) {
            this.ordenados = new ArrayList<>(datos);
            this.ordenados.sort(
                Comparator.comparingDouble(Estudiante::getPromedio).reversed()
                    .thenComparing(Estudiante::getApellidos, String.CASE_INSENSITIVE_ORDER)
            );
        }

        @Override
        public boolean tieneSiguiente() {
            return posicion < ordenados.size();
        }

        @Override
        public Estudiante siguiente() {
            if (!tieneSiguiente()) {
                throw new NoSuchElementException("No hay mas estudiantes en el ranking.");
            }
            return ordenados.get(posicion++);
        }

        @Override
        public void reiniciar() {
            posicion = 0;
        }
    }
}

