package subsistema;

import modelo.Estudiante;
import java.util.List;

public class GeneradorCodigo {

    public void validarCodigoUnico(String codigo, List<Estudiante> existentes) {
        for (Estudiante e : existentes) {
            if (e.getCodigo().equals(codigo)) {
                throw new IllegalArgumentException("Ya existe un estudiante registrado con el código: " + codigo);
            }
        }
    }
}