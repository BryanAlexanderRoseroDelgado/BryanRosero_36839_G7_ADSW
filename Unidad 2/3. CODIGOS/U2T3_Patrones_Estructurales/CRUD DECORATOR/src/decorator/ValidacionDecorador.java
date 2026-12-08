package decorator;

import componente.IEstudianteServicio;
import java.util.Locale;

public class ValidacionDecorador extends EstudianteDecorador {

    public ValidacionDecorador(IEstudianteServicio envuelto) {
        super(envuelto);
    }

    @Override
    public void registrar(String codigo, String nombres, String apellidos, String correo, String p1Str, String p2Str, String p3Str) {
        String codigoLimpio = validarCodigo(codigo);
        validarTexto(nombres, apellidos, correo);
        String n1 = validarYNormalizarNota(p1Str, "Parcial 1");
        String n2 = validarYNormalizarNota(p2Str, "Parcial 2");
        String n3 = validarYNormalizarNota(p3Str, "Parcial 3");

        super.registrar(codigoLimpio, nombres.trim(), apellidos.trim(), correo.trim(), n1, n2, n3);
    }

    @Override
    public void actualizar(String codigo, String nombres, String apellidos, String correo, String p1Str, String p2Str, String p3Str) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un estudiante de la tabla para actualizar.");
        }
        validarTexto(nombres, apellidos, correo);
        String n1 = validarYNormalizarNota(p1Str, "Parcial 1");
        String n2 = validarYNormalizarNota(p2Str, "Parcial 2");
        String n3 = validarYNormalizarNota(p3Str, "Parcial 3");

        super.actualizar(codigo.trim(), nombres.trim(), apellidos.trim(), correo.trim(), n1, n2, n3);
    }

    private String validarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código (ID) es obligatorio.");
        }
        String limpio = codigo.trim();
        if (!limpio.matches("^L00\\d{6}$")) {
            throw new IllegalArgumentException("El código debe tener la estructura L00XXXXXX (ej. L00412021, L00007077).");
        }
        return limpio;
    }

    private void validarTexto(String nombres, String apellidos, String correo) {
        if (nombres == null || nombres.trim().isEmpty() ||
            apellidos == null || apellidos.trim().isEmpty() ||
            correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("Nombres, apellidos y correo son obligatorios (no pueden estar vacíos).");
        }
        if (!correo.contains("@") || !correo.contains(".")) {
            throw new IllegalArgumentException("El correo electrónico no tiene un formato válido.");
        }
    }

    private String validarYNormalizarNota(String valorStr, String nombreCampo) {
        // 1. No permitir vacíos o nulos (el "0" sí pasa porque no es vacío)
        if (valorStr == null || valorStr.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " no puede estar vacío (ingrese 0 si corresponde).");
        }

        // Reemplazar coma por punto si el usuario escribe con coma decimal
        String limpio = valorStr.trim().replace(",", ".");

        // 2. Validar formato numérico y verificar que no tenga más de 2 decimales
        if (!limpio.matches("^-?\\d+(\\.\\d+)?$")) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " debe ser un valor numérico válido.");
        }

        if (limpio.contains(".")) {
            String parteDecimal = limpio.split("\\.")[1];
            if (parteDecimal.length() > 2) {
                throw new IllegalArgumentException("Error en " + nombreCampo + ": solo se permiten máximo 2 decimales.");
            }
        }

        double valor = Double.parseDouble(limpio);

        // 3. Validar rango estrictamente entre 0 y 20 (0 es válido y distinto de nulo)
        if (valor < 0.0 || valor > 20.0) {
            throw new IllegalArgumentException("El valor de " + nombreCampo + " debe estar entre 0.00 y 20.00.");
        }

        // 4. Rellenar automáticamente con ceros a 2 decimales (ej: 15 -> 15.00, 15.4 -> 15.40)
        return String.format(Locale.US, "%.2f", valor);
    }
}