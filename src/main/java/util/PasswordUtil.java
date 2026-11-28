package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash password dengan PBKDF2WithHmacSHA256 + salt acak.
 * Format yang disimpan di kolom users.password_hash:
 *   iterasi:saltBase64:hashBase64
 */
public final class PasswordUtil {

    private static final String ALGORITMA = "PBKDF2WithHmacSHA256";
    private static final int ITERASI = 65_536;
    private static final int PANJANG_KUNCI = 256;
    private static final int PANJANG_SALT = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    public static String hash(String password) {
        byte[] salt = new byte[PANJANG_SALT];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(password.toCharArray(), salt, ITERASI);
        Base64.Encoder enc = Base64.getEncoder();
        return ITERASI + ":" + enc.encodeToString(salt) + ":" + enc.encodeToString(hash);
    }

    public static boolean verifikasi(String password, String tersimpan) {
        if (password == null || tersimpan == null) {
            return false;
        }
        String[] bagian = tersimpan.split(":");
        if (bagian.length != 3) {
            return false;
        }
        try {
            int iterasi = Integer.parseInt(bagian[0]);
            byte[] salt = Base64.getDecoder().decode(bagian[1]);
            byte[] hashAsli = Base64.getDecoder().decode(bagian[2]);
            byte[] hashUji = pbkdf2(password.toCharArray(), salt, iterasi);
            // perbandingan waktu-konstan untuk mencegah timing attack
            return MessageDigest.isEqual(hashAsli, hashUji);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterasi) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterasi, PANJANG_KUNCI);
        try {
            return SecretKeyFactory.getInstance(ALGORITMA).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("PBKDF2 tidak tersedia", e);
        } finally {
            spec.clearPassword();
        }
    }

    /** Dipakai sekali untuk membuat hash di seed.sql: java -cp out util.PasswordUtil admin123 */
    public static void main(String[] args) {
        for (String p : args) {
            System.out.println(p + " -> " + hash(p));
        }
    }
}
