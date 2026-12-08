package modelo.iterator;

import modelo.Estudiante;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * [PATRON ITERATOR - Participante: ConcreteAggregate (Agregado Concreto) + ConcreteIterators]
 *
 * Encapsula la coleccion interna de estudiantes y provee multiples estrategias
 * de recorrido independientes (secuencial, filtrado por estado State, filtrado por
 * resultado APROBADO/NO APROBADO, y ranking descendente por promedio).
 */
public class CatalogoEstudiantes implements ColeccionEstudiantes {
    private final List<Estudiante> estudiantes;

    public CatalogoEstudiantes(List<Estudiante> estudiantes) {
        if (estudiantes == null) {
            this.estudiantes = new ArrayList<>();
        } else {
            this.estudiantes = new ArrayList<>(estudiantes);
        }
    }

    @Override
    public IteradorEstudiantes crearIteradorTodos() {
        return new IteradorSecuencial(estudiantes);
    }

    @Override
    public IteradorEstudiantes crearIteradorPorEstado(String nombreEstado) {
        return new IteradorFiltradoEstado(estudiantes, nombreEstado);
    }

    @Override
    public IteradorEstudiantes crearIteradorPorResultado(String resultado) {
        return new IteradorFiltradoResultado(estudiantes, resultado);
    }

    @Override
    public IteradorEstudiantes crearIteradorRanking() {
        return new IteradorRanking(estudiantes);
    }

    @Override
    public int getTotal() {
        return estudiantes.size();
    }

    /**
     * [ConcreteIterator]: Recorrido secuencial completo en orden de registro.
     */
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
                throw new NoSuchElementException("No hay mas estudiantes en el iterador secuencial.");
            }
            return datos.get(posicion++);
        }

        @Override
        public void reiniciar() {
            posicion = 0;
        }
    }

    /**
     * [ConcreteIterator]: Recorrido selectivo por estado academico (patron State).
     */
    private static class IteradorFiltradoEstado implements IteradorEstudiantes {
        private final List<Estudiante> datos;
        private final String estadoBuscado;
        private int posicion = 0;

        IteradorFiltradoEstado(List<Estudiante> datos, String estadoBuscado) {
            this.datos = datos;
            this.estadoBuscado = estadoBuscado == null ? "" : estadoBuscado.trim();
            avanzarAlSiguienteValido();
        }

        private void avanzarAlSiguienteValido() {
            while (posicion < datos.size()
                    && !datos.get(posicion).getNombreEstado().equalsIgnoreCase(estadoBuscado)) {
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
                throw new NoSuchElementException("No hay mas estudiantes con estado " + estadoBuscado + ".");
            }
            Estudiante actual = datos.get(posicion++);
            avanzarAlSiguienteValido();
            return actual;
        }

        @Override
        public void reiniciar() {
            posicion = 0;
            avanzarAlSiguienteValido();
        }
    }

    /**
     * [ConcreteIterator]: Recorrido selectivo por resultado ("APROBADO" / "NO APROBADO").
     */
    private static class IteradorFiltradoResultado implements IteradorEstudiantes {
        private final List<Estudiante> datos;
        private final String resultadoBuscado;
        private int posicion = 0;

        IteradorFiltradoResultado(List<Estudiante> datos, String resultadoBuscado) {
            this.datos = datos;
            this.resultadoBuscado = resultadoBuscado == null ? "" : resultadoBuscado.trim();
            avanzarAlSiguienteValido();
        }

        private void avanzarAlSiguienteValido() {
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
            avanzarAlSiguienteValido();
            return actual;
        }

        @Override
        public void reiniciar() {
            posicion = 0;
            avanzarAlSiguienteValido();
        }
    }

    /**
     * [ConcreteIterator]: Recorrido ordenado por promedio descendente (mayor a menor).
     */
    private static class IteradorRanking implements IteradorEstudiantes {
        private final List<Estudiante> ordenados;
        private int posicion = 0;

        IteradorRanking(List<Estudiante> datos) {
            this.ordenados = new ArrayList<>(datos);
            this.ordenados.sort(
                Comparator.comparingDouble(Estudiante::getPromedio).reversed()
                    .thenComparing(Estudiante::getApellidos, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Estudiante::getNombres, String.CASE_INSENSITIVE_ORDER)
            );
        }

        @Override
        public boolean tieneSiguiente() {
            return posicion < ordenados.size();
        }

        @Override
        public Estudiante siguiente() {
            if (!tieneSiguiente()) {
                throw new NoSuchElementException("No hay mas estudiantes en el iterador de ranking.");
            }
            return ordenados.get(posicion++);
        }

        @Override
        public void reiniciar() {
            posicion = 0;
        }
    }
}

