package subsistema;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ValidadorNotas {

    public String validarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código (ID) es obligatorio.");
        }
        String limpio = codigo.trim();
        if (!limpio.matches("^L00\\d{6}$")) {
            throw new IllegalArgumentException("El código debe tener la estructura L00XXXXXX (ej. L00412021, L00007077).");
        }
        return limpio;
    }

    public void validarDatosPersonales(String nombres, String apellidos, String correo) {
        if (nombres == null || nombres.trim().isEmpty() ||
            apellidos == null || apellidos.trim().isEmpty() ||
            correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("Nombres, apellidos y correo son obligatorios (no pueden estar vacíos).");
        }
        if (!correo.contains("@") || !correo.contains(".")) {
            throw new IllegalArgumentException("El correo electrónico no tiene un formato válido.");
        }
    }

    public double validarYNormalizarNota(String valorStr, String nombreParcial) {
        // Verifica vacío o nulo sin confundir el "0" con vacío
        if (valorStr == null || valorStr.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + nombreParcial + " no puede estar vacío (ingrese 0 si corresponde).");
        }

        String limpio = valorStr.trim().replace(",", ".");

        if (!limpio.matches("^-?\\d+(\\.\\d+)?$")) {
            throw new IllegalArgumentException("El campo " + nombreParcial + " debe ser un número válido.");
        }

        // Si ingresa más de 2 decimales, lanza error
        if (limpio.contains(".")) {
            String parteDecimal = limpio.split("\\.")[1];
            if (parteDecimal.length() > 2) {
                throw new IllegalArgumentException("Error en " + nombreParcial + ": solo se permiten máximo 2 decimales.");
            }
        }

        double valor = Double.parseDouble(limpio);

        if (valor < 0.0 || valor > 20.0) {
            throw new IllegalArgumentException("La nota de " + nombreParcial + " debe estar entre 0.00 y 20.00.");
        }

        // Normaliza a escala de 2 decimales (ej. 14 -> 14.00, 14.5 -> 14.50)
        return BigDecimal.valueOf(valor)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}