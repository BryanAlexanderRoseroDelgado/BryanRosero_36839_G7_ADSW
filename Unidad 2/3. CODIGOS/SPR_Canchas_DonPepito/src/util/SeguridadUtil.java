package util;

import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import java.util.UUID;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utilidad criptográfica para RF-002 (hash con sal y verificación segura).
 */
public final class SeguridadUtil {
    private static final SecureRandom RNG = new SecureRandom();
    private static final int ITERACIONES = 10000;

    private SeguridadUtil() {}

    public static String hashPassword(String password) {
        byte[] salt = new byte[16];
        RNG.nextBytes(salt);
        byte[] hash = pbkdf2(password.toCharArray(), salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verificarPassword(String password, String almacenado) {
        if (password == null || almacenado == null || !almacenado.contains(":")) return false;
        String[] partes = almacenado.split(":");
        byte[] salt = Base64.getDecoder().decode(partes[0]);
        byte[] esperado = Base64.getDecoder().decode(partes[1]);
        byte[] actual = pbkdf2(password.toCharArray(), salt);
        if (esperado.length != actual.length) return false;
        int diff = 0;
        for (int i = 0; i < esperado.length; i++) diff |= esperado[i] ^ actual[i];
        return diff == 0;
    }

    public static String nuevoTokenSesion() {
        return UUID.randomUUID().toString();
    }

    private static byte[] pbkdf2(char[] password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, ITERACIONES, 256);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            return new String(password).getBytes(StandardCharsets.UTF_8);
        }
    }
}
