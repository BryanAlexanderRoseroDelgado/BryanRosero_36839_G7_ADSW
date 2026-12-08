package modelo;

import modelo.state.EstadoAprobado;
import modelo.state.EstadoNoAprobado;
import modelo.state.EstadoResultado;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Entidad Estudiante con las reglas de validacion exactas:
 * - id: texto obligatorio unico con formato L00XXXXXX (ej. L00412021, L00007077)
 * - apellidos: texto obligatorio
 * - nombres: texto obligatorio
 * - email: texto obligatorio con formato valido
 * - notaP1, notaP2, notaP3: decimales obligatorios entre 0.00 y 20.00
 * - promedio: calculado (P1 + P2 + P3) / 3 con 2 decimales (solo lectura, no editable)
 * - resultado: "APROBADO" si promedio >= 14.00, caso contrario "NO APROBADO"
 *
 * [PATRON STATE - Participante: Context (Contexto)]:
 * Mantiene una referencia a EstadoResultado para delegar el resultado y su detalle.
 */
public class Estudiante {
    public static final double NOTA_MINIMA = 0.0;
    public static final double NOTA_MAXIMA = 20.0;
    private static final Pattern PATRON_EMAIL = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private final String id;
    private String apellidos;
    private String nombres;
    private String email;
    private double notaP1;
    private double notaP2;
    private double notaP3;
    private double promedio; // Solo lectura: calculado automaticamente
    private EstadoResultado estado; // [PATRON STATE]

    public Estudiante(String id, String apellidos, String nombres, String email,
                      double notaP1, double notaP2, double notaP3) {
        if (!esIdValido(id)) {
            throw new IllegalArgumentException(
                "El ID es obligatorio y debe tener el formato L00XXXXXX (ej. L00412021, L00007077)."
            );
        }
        this.id = id.trim();
        this.apellidos = validarTextoObligatorio(apellidos, "apellidos");
        this.nombres = validarTextoObligatorio(nombres, "nombres");
        this.email = validarEmailObligatorio(email);
        this.notaP1 = validarNotaObligatoria(notaP1, "Nota P1");
        this.notaP2 = validarNotaObligatoria(notaP2, "Nota P2");
        this.notaP3 = validarNotaObligatoria(notaP3, "Nota P3");
        recalcularPromedioYEstado();
    }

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

    public static String validarTextoObligatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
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

    public static double validarNotaObligatoria(double nota, String campo) {
        if (Double.isNaN(nota) || Double.isInfinite(nota) || nota < NOTA_MINIMA || nota > NOTA_MAXIMA) {
            throw new IllegalArgumentException(
                String.format(Locale.US, "La %s es obligatoria y debe estar entre %.2f y %.2f.",
                    campo, NOTA_MINIMA, NOTA_MAXIMA)
            );
        }
        return redondearDosDecimales(nota);
    }

    private static double redondearDosDecimales(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private void recalcularPromedioYEstado() {
        this.promedio = redondearDosDecimales((notaP1 + notaP2 + notaP3) / 3.0);
        if (this.estado == null) {
            this.estado = this.promedio >= EstadoResultado.NOTA_MINIMA_APROBACION
                ? new EstadoAprobado()
                : new EstadoNoAprobado();
        } else {
            this.estado.evaluarTransicion(this);
        }
    }

    public void evaluarEstado() {
        recalcularPromedioYEstado();
    }

    public void cambiarEstado(EstadoResultado nuevoEstado) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = nuevoEstado;
    }

    // --- Getters (promedio y resultado no tienen setter) ---
    public String getId() { return id; }
    public String getApellidos() { return apellidos; }
    public String getNombres() { return nombres; }
    public String getEmail() { return email; }
    public double getNotaP1() { return notaP1; }
    public double getNotaP2() { return notaP2; }
    public double getNotaP3() { return notaP3; }
    public double getPromedio() { return promedio; }
    public String getResultado() { return estado.getResultado(); }
    public EstadoResultado getEstado() { return estado; }
    public String getDetalleEstado() { return estado.obtenerDetalle(this); }

    // --- Setters solo para campos editables ---
    public void setApellidos(String apellidos) {
        this.apellidos = validarTextoObligatorio(apellidos, "apellidos");
    }

    public void setNombres(String nombres) {
        this.nombres = validarTextoObligatorio(nombres, "nombres");
    }

    public void setEmail(String email) {
        this.email = validarEmailObligatorio(email);
    }

    public void setNotasParciales(double notaP1, double notaP2, double notaP3) {
        this.notaP1 = validarNotaObligatoria(notaP1, "Nota P1");
        this.notaP2 = validarNotaObligatoria(notaP2, "Nota P2");
        this.notaP3 = validarNotaObligatoria(notaP3, "Nota P3");
        recalcularPromedioYEstado();
    }
}

