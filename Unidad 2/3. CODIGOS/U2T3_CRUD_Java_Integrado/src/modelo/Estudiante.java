package modelo;

import modelo.composite.ActividadEvaluada;
import modelo.composite.ComponenteEvaluacion;
import modelo.composite.EvaluacionCompuesta;
import modelo.state.EstadoAcademico;
import modelo.state.EstadoSinCalificar;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

/**
 * Entidad principal del dominio academico (migrada desde C++ y extendida).
 *
 * Reglas de negocio obligatorias:
 * - id: texto obligatorio unico con estructura L00XXXXXX (ej. L00412021, L00007077).
 * - apellidos: texto obligatorio.
 * - nombres: texto obligatorio.
 * - email: texto obligatorio con formato valido.
 * - nota P1, P2, P3: decimales obligatorios en el rango [0.00, 20.00].
 * - promedio: decimal calculado (P1 + P2 + P3) / 3 con 2 decimales (solo lectura, no editable).
 * - resultado: "APROBADO" si promedio >= 14.00; en caso contrario "NO APROBADO".
 *
 * Participacion en patrones:
 * - [PATRON STATE - Participante: Context (Contexto)]: Mantiene su EstadoAcademico actual.
 * - [PATRON COMPOSITE - Participante: Client / Poseedor del arbol]: Modela cada parcial
 *   como una EvaluacionCompuesta (nota directa o rubros ponderados) y genera el consolidado.
 */
public class Estudiante {
    private static final Pattern PATRON_EMAIL = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private final String id;
    private String apellidos;
    private String nombres;
    private String email;

    // [PATRON COMPOSITE]: Tres parciales obligatorios modelados como EvaluacionCompuesta
    private final EvaluacionCompuesta[] parciales;

    // Atributos academicos utilizados por el patron Decorator para ajustes opcionales
    private boolean asistenciaDestacada;
    private boolean proyectoIntegrador;
    private double penalizacionAcumulada;

    // Nota de recuperacion (aplicable solo en EstadoSupletorio)
    private Double notaSupletorio;

    // [PATRON STATE]: Estado academico actual del estudiante
    private EstadoAcademico estadoActual;

    /**
     * Constructor completo con todas las validaciones obligatorias (ID, apellidos,
     * nombres, email y notas de 1er, 2do y 3er parcial).
     */
    public Estudiante(String id, String apellidos, String nombres, String email,
                      double notaP1, double notaP2, double notaP3) {
        this(id, apellidos, nombres, email);
        registrarNotaParcialDirecta(1, notaP1);
        registrarNotaParcialDirecta(2, notaP2);
        registrarNotaParcialDirecta(3, notaP3);
    }

    /**
     * Constructor base para carga inicial o construccion progresiva de rubros Composite
     * antes de asignar los tres parciales obligatorios.
     */
    public Estudiante(String id, String apellidos, String nombres, String email) {
        if (!esIdValido(id)) {
            throw new IllegalArgumentException(
                "El ID es obligatorio y debe seguir el formato L00XXXXXX (ej. L00412021, L00007077)."
            );
        }
        this.id = id.trim();
        this.apellidos = validarTextoObligatorio(apellidos, "apellidos");
        this.nombres = validarTextoObligatorio(nombres, "nombres");
        this.email = validarEmailObligatorio(email);
        this.parciales = new EvaluacionCompuesta[] {
            new EvaluacionCompuesta("Primer Parcial", 1.0),
            new EvaluacionCompuesta("Segundo Parcial", 1.0),
            new EvaluacionCompuesta("Tercer Parcial", 1.0)
        };
        this.asistenciaDestacada = false;
        this.proyectoIntegrador = false;
        this.penalizacionAcumulada = 0.0;
        this.notaSupletorio = null;
        this.estadoActual = new EstadoSinCalificar();
    }

    public static String validarTextoObligatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio y no puede quedar vacio.");
        }
        return valor.trim();
    }

    public static String validarEmailObligatorio(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo email es obligatorio.");
        }
        String limpio = email.trim();
        if (!PATRON_EMAIL.matcher(limpio).matches()) {
            throw new IllegalArgumentException("El email '" + limpio + "' no tiene un formato valido.");
        }
        return limpio;
    }

    public static boolean esEmailValido(String email) {
        return email != null && PATRON_EMAIL.matcher(email.trim()).matches();
    }

    /**
     * Valida la estructura institucional obligatoria L00XXXXXX (9 caracteres).
     */
    public static boolean esIdValido(String id) {
        if (id == null) {
            return false;
        }
        String limpio = id.trim();
        if (limpio.length() != 9 || !limpio.startsWith("L00")) {
            return false;
        }
        for (int i = 3; i < 9; i++) {
            if (!Character.isDigit(limpio.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static void validarNumeroParcial(int numeroParcial) {
        if (numeroParcial < 1 || numeroParcial > 3) {
            throw new IllegalArgumentException("El numero de parcial debe ser 1, 2 o 3.");
        }
    }

    public static double redondearDosDecimales(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    // --- Operaciones delegadas al patron STATE ---

    public void registrarNotaParcialDirecta(int numeroParcial, double nota) {
        validarNumeroParcial(numeroParcial);
        ActividadEvaluada notaDirecta = new ActividadEvaluada("Nota Directa Parcial " + numeroParcial, nota, 1.0);
        estadoActual.registrarParcial(this, numeroParcial, notaDirecta);
    }

    public void registrarEvaluacionParcial(int numeroParcial, ComponenteEvaluacion evaluacion) {
        validarNumeroParcial(numeroParcial);
        if (evaluacion == null) {
            throw new IllegalArgumentException("La evaluacion del parcial no puede ser nula.");
        }
        estadoActual.registrarParcial(this, numeroParcial, evaluacion);
    }

    public void agregarRubroAParcial(int numeroParcial, String nombreRubro, double nota, double peso) {
        validarNumeroParcial(numeroParcial);
        EvaluacionCompuesta actual = parciales[numeroParcial - 1];
        EvaluacionCompuesta actualizado = new EvaluacionCompuesta("Parcial " + numeroParcial, 1.0);
        for (ComponenteEvaluacion comp : actual.getComponentes()) {
            if (!comp.getNombre().startsWith("Nota Directa")) {
                actualizado.agregar(comp);
            }
        }
        actualizado.agregar(new ActividadEvaluada(nombreRubro, nota, peso));
        estadoActual.registrarParcial(this, numeroParcial, actualizado);
    }

    public void aplicarRecuperacion(double notaSupletorio) {
        estadoActual.aplicarRecuperacion(this, notaSupletorio);
    }

    public void evaluarEstado() {
        estadoActual.evaluarTransicion(this);
    }

    public boolean puedeGenerarCertificado() {
        return estadoActual.puedeGenerarCertificado();
    }

    public String obtenerDiagnosticoEstado() {
        return estadoActual.obtenerDiagnostico(this);
    }

    public void asignarEvaluacionParcial(int numeroParcial, ComponenteEvaluacion evaluacion) {
        validarNumeroParcial(numeroParcial);
        EvaluacionCompuesta destino = parciales[numeroParcial - 1];
        destino.limpiar();
        if (evaluacion instanceof EvaluacionCompuesta compuesta) {
            for (ComponenteEvaluacion hijo : compuesta.getComponentes()) {
                destino.agregar(hijo);
            }
        } else {
            destino.agregar(evaluacion);
        }
    }

    public void cambiarEstado(EstadoAcademico nuevoEstado) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El nuevo estado no puede ser nulo.");
        }
        this.estadoActual = nuevoEstado;
    }

    // --- Calculos apoyados en el arbol COMPOSITE y reglas de promedio ---

    public boolean tieneParcialRegistrado(int numeroParcial) {
        validarNumeroParcial(numeroParcial);
        return !parciales[numeroParcial - 1].estaVacia();
    }

    public boolean tieneTresParcialesRegistrados() {
        return contarParcialesRegistrados() == 3;
    }

    public double getNotaParcial(int numeroParcial) {
        validarNumeroParcial(numeroParcial);
        return redondearDosDecimales(parciales[numeroParcial - 1].calcularNota());
    }

    public EvaluacionCompuesta getParcial(int numeroParcial) {
        validarNumeroParcial(numeroParcial);
        return parciales[numeroParcial - 1];
    }

    public EvaluacionCompuesta getConsolidadoSemestral() {
        EvaluacionCompuesta consolidado = new EvaluacionCompuesta("Consolidado Semestral (3 Parciales)", 1.0);
        for (EvaluacionCompuesta parcial : parciales) {
            consolidado.agregar(parcial);
        }
        return consolidado;
    }

    public int contarParcialesRegistrados() {
        int contador = 0;
        for (EvaluacionCompuesta parcial : parciales) {
            if (!parcial.estaVacia()) {
                contador++;
            }
        }
        return contador;
    }

    public double sumarNotasParcialesRegistrados() {
        double suma = 0.0;
        for (EvaluacionCompuesta parcial : parciales) {
            if (!parcial.estaVacia()) {
                suma += parcial.calcularNota();
            }
        }
        return suma;
    }

    public double calcularPromedioParcialesRegistrados() {
        int registrados = contarParcialesRegistrados();
        if (registrados == 0) {
            return 0.0;
        }
        return redondearDosDecimales(sumarNotasParcialesRegistrados() / registrados);
    }

    /**
     * Promedio calculado de solo lectura: (P1 + P2 + P3) / 3 redondeado a 2 decimales.
     * El usuario no puede editar este campo directamente.
     */
    public double getPromedio() {
        double suma = parciales[0].calcularNota() + parciales[1].calcularNota() + parciales[2].calcularNota();
        return redondearDosDecimales(suma / 3.0);
    }

    public double calcularPromedioTresParciales() {
        return getPromedio();
    }

    /**
     * Resultado academico derivado del promedio:
     * "APROBADO" si promedio >= 14.00; en caso contrario "NO APROBADO".
     */
    public String getResultado() {
        if (!tieneTresParcialesRegistrados()) {
            return "NO APROBADO";
        }
        return getPromedio() >= EstadoAcademico.NOTA_APROBACION ? "APROBADO" : "NO APROBADO";
    }

    // --- Getters y Setters (sin setter para promedio ni resultado) ---

    public String getId() { return id; }
    public String getApellidos() { return apellidos; }
    public String getNombres() { return nombres; }
    public String getEmail() { return email; }
    public EstadoAcademico getEstadoActual() { return estadoActual; }
    public String getNombreEstado() { return estadoActual.getNombreEstado(); }

    public boolean isAsistenciaDestacada() { return asistenciaDestacada; }
    public boolean isProyectoIntegrador() { return proyectoIntegrador; }
    public double getPenalizacionAcumulada() { return penalizacionAcumulada; }
    public Double getNotaSupletorio() { return notaSupletorio; }

    public void setApellidos(String apellidos) {
        this.apellidos = validarTextoObligatorio(apellidos, "apellidos");
    }

    public void setNombres(String nombres) {
        this.nombres = validarTextoObligatorio(nombres, "nombres");
    }

    public void setEmail(String email) {
        this.email = validarEmailObligatorio(email);
    }

    public void setAsistenciaDestacada(boolean asistenciaDestacada) {
        this.asistenciaDestacada = asistenciaDestacada;
    }

    public void setProyectoIntegrador(boolean proyectoIntegrador) {
        this.proyectoIntegrador = proyectoIntegrador;
    }

    public void setPenalizacionAcumulada(double penalizacionAcumulada) {
        if (Double.isNaN(penalizacionAcumulada) || penalizacionAcumulada < 0.0 || penalizacionAcumulada > 20.0) {
            throw new IllegalArgumentException("La penalizacion debe estar entre 0.00 y 20.00 puntos.");
        }
        this.penalizacionAcumulada = redondearDosDecimales(penalizacionAcumulada);
    }

    public void setNotaSupletorio(Double notaSupletorio) {
        if (notaSupletorio != null) {
            ActividadEvaluada.validarNota(notaSupletorio);
            this.notaSupletorio = redondearDosDecimales(notaSupletorio);
        } else {
            this.notaSupletorio = null;
        }
    }
}
