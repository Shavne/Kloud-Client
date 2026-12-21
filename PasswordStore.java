package kloup.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Guarda solo salt y hash PBKDF2; nunca la contraseña. */
public final class PasswordStore {
    private static final int ITERATIONS = 600_000;
    private static final int OLD_ITERATIONS = 210_000;
    private final Path file;

    public PasswordStore(Path file) { this.file = file; }

    public boolean exists() { return Files.exists(file); }

    public void create(char[] password) throws IOException, GeneralSecurityException {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        Base64.Encoder b64 = Base64.getEncoder();
        Files.createDirectories(file.getParent());
        AtomicFile.write(file, ITERATIONS + ":" + b64.encodeToString(salt) + ":"
                + b64.encodeToString(hash(password, salt, ITERATIONS)));
    }

    public boolean isReadable() { return read() != null; }

    public boolean verify(char[] password) {
        Stored stored = read();
        if (stored == null) return false;
        try {
            return MessageDigest.isEqual(stored.hash(), hash(password, stored.salt(), stored.iterations()));
        } catch (GeneralSecurityException e) {
            return false;
        }
    }

    private record Stored(int iterations, byte[] salt, byte[] hash) {}

    /** Acepta también el formato "salt:hash" de la 0.1.1. */
    private Stored read() {
        try {
            String[] parts = Files.readString(file).trim().split(":");
            if (parts.length != 2 && parts.length != 3) return null;
            int iterations = parts.length == 3 ? Integer.parseInt(parts[0]) : OLD_ITERATIONS;
            byte[] salt = Base64.getDecoder().decode(parts[parts.length - 2]);
            byte[] hash = Base64.getDecoder().decode(parts[parts.length - 1]);
            boolean valid = iterations >= OLD_ITERATIONS && iterations <= 2_000_000
                    && salt.length == 16 && hash.length == 32;
            return valid ? new Stored(iterations, salt, hash) : null;
        } catch (IOException | IllegalArgumentException e) {
            return null;
        }
    }

    private static byte[] hash(char[] password, byte[] salt, int iterations) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
