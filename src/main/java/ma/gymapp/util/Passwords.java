package ma.gymapp.util;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Les mots de passe ne sont jamais enregistrés en clair : on garde « itérations:sel:empreinte ». */
public class Passwords {
    private static final int ITERATIONS = 210000;

    public static String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt); // Le sel rend chaque empreinte unique.
        return ITERATIONS + ":" + Base64.getEncoder().encodeToString(salt) + ":" + compute(password, salt);
    }

    public static boolean matches(String password, String stored) {
        String[] parts = stored.split(":");
        byte[] salt = Base64.getDecoder().decode(parts[1]);
        return compute(password, salt).equals(parts[2]);
    }

    private static String compute(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256);
            byte[] result = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(result);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
