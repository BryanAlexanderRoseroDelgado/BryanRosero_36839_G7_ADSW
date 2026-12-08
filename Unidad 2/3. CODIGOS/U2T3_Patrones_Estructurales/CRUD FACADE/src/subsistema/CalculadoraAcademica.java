package subsistema;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculadoraAcademica {
    private static final double NOTA_MINIMA_APROBACION = 14.00;

    public double calcularPromedio(double p1, double p2, double p3) {
        double raw = (p1 + p2 + p3) / 3.0;
        return BigDecimal.valueOf(raw)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public String determinarEstado(double promedio) {
        return promedio >= NOTA_MINIMA_APROBACION ? "APROBADO" : "REPROBADO";
    }
}