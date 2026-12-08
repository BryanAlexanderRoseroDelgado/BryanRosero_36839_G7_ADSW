package decorator;

import componente.EstudianteRepositorio;
import componente.IEstudianteServicio;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculoNotasDecorador extends EstudianteDecorador {

    public CalculoNotasDecorador(IEstudianteServicio envuelto) {
        super(envuelto);
    }

    @Override
    public void registrar(String codigo, String nombres, String apellidos, String correo, String p1Str, String p2Str, String p3Str) {
        double p1 = Double.parseDouble(p1Str);
        double p2 = Double.parseDouble(p2Str);
        double p3 = Double.parseDouble(p3Str);

        double promedio = calcularPromedioRedondeado(p1, p2, p3);
        String estado = determinarEstado(promedio);

        if (envuelto instanceof EstudianteRepositorio repo) {
            repo.guardarProcesado(codigo, nombres, apellidos, correo, p1, p2, p3, promedio, estado);
        } else {
            super.registrar(codigo, nombres, apellidos, correo, p1Str, p2Str, p3Str);
        }
    }

    @Override
    public void actualizar(String codigo, String nombres, String apellidos, String correo, String p1Str, String p2Str, String p3Str) {
        double p1 = Double.parseDouble(p1Str);
        double p2 = Double.parseDouble(p2Str);
        double p3 = Double.parseDouble(p3Str);

        double promedio = calcularPromedioRedondeado(p1, p2, p3);
        String estado = determinarEstado(promedio);

        if (envuelto instanceof EstudianteRepositorio repo) {
            repo.actualizarProcesado(codigo, nombres, apellidos, correo, p1, p2, p3, promedio, estado);
        } else {
            super.actualizar(codigo, nombres, apellidos, correo, p1Str, p2Str, p3Str);
        }
    }

    private double calcularPromedioRedondeado(double p1, double p2, double p3) {
        double raw = (p1 + p2 + p3) / 3.0;
        return BigDecimal.valueOf(raw)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private String determinarEstado(double promedio) {
        return promedio >= 14.00 ? "APROBADO" : "REPROBADO";
    }
}