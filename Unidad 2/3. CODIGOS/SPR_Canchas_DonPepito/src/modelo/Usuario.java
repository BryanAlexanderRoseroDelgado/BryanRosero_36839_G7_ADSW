package modelo;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Usuario autenticado del sistema SPR + GI con rol RBAC (RF-002).
 */
public class Usuario {
    private final String id;
    private final String nombre;
    private final String correo;
    private final String rol; // CLIENTE, VENDEDOR, ADMINISTRADOR
    private final String passwordHash;
    private int intentosFallidos;
    private long bloqueadoHastaEpochMs;

    public Usuario(String id, String nombre, String correo, String rol, String passwordHash) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo.toLowerCase();
        this.rol = rol.toUpperCase();
        this.passwordHash = passwordHash;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getRol() { return rol; }
    public String getPasswordHash() { return passwordHash; }
    public int getIntentosFallidos() { return intentosFallidos; }
    public long getBloqueadoHastaEpochMs() { return bloqueadoHastaEpochMs; }

    public void registrarIntentoFallido(long ahoraMs) {
        this.intentosFallidos++;
        if (this.intentosFallidos >= 5) {
            // RF-002: bloqueo de 5 minutos tras 5 intentos fallidos
            this.bloqueadoHastaEpochMs = ahoraMs + 5 * 60 * 1000L;
            this.intentosFallidos = 0;
        }
    }

    public void reiniciarIntentos() {
        this.intentosFallidos = 0;
        this.bloqueadoHastaEpochMs = 0L;
    }

    public long segundosBloqueoRestantes(long ahoraMs) {
        if (bloqueadoHastaEpochMs <= ahoraMs) return 0;
        return (bloqueadoHastaEpochMs - ahoraMs + 999) / 1000;
    }

    public Map<String, Object> toPublicMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("nombre", nombre);
        m.put("correo", correo);
        m.put("rol", rol);
        return m;
    }
}
