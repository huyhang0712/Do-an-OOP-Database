package com.clinic.DungChung.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Băm và kiểm tra mật khẩu bằng PBKDF2-WithHmacSHA256 kèm salt ngẫu nhiên (chỉ dùng JDK).
 * Định dạng lưu: pbkdf2$<số vòng lặp>$<salt base64>$<hash base64>  (khoảng 90 ký tự, vừa VARCHAR(255)).
 */
public final class PasswordUtil {

    private static final String PREFIX = "pbkdf2";
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 120_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private static final String UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijkmnpqrstuvwxyz";
    private static final String DIGIT = "23456789";

    private PasswordUtil() {
    }

    /** Sinh mật khẩu ngẫu nhiên (SecureRandom) gồm chữ hoa, chữ thường và chữ số, độ dài tối thiểu 8. */
    public static String randomPassword(int length) {
        int len = Math.max(8, length);
        String all = UPPER + LOWER + DIGIT;
        char[] out = new char[len];
        out[0] = UPPER.charAt(RANDOM.nextInt(UPPER.length()));
        out[1] = LOWER.charAt(RANDOM.nextInt(LOWER.length()));
        out[2] = DIGIT.charAt(RANDOM.nextInt(DIGIT.length()));
        for (int i = 3; i < len; i++) {
            out[i] = all.charAt(RANDOM.nextInt(all.length()));
        }
        for (int i = len - 1; i > 0; i--) { // xáo trộn để ba ký tự đầu không cố định vị trí
            int j = RANDOM.nextInt(i + 1);
            char t = out[i];
            out[i] = out[j];
            out[j] = t;
        }
        return new String(out);
    }

    /** Băm mật khẩu thô thành chuỗi để lưu vào USER.password. */
    public static String hash(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("Mật khẩu không được null");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(rawPassword.toCharArray(), salt, ITERATIONS);
        Base64.Encoder enc = Base64.getEncoder();
        return PREFIX + "$" + ITERATIONS + "$" + enc.encodeToString(salt) + "$" + enc.encodeToString(hash);
    }

    /** So khớp mật khẩu thô với chuỗi đã băm. Trả false nếu định dạng không hợp lệ. */
    public static boolean verify(String rawPassword, String stored) {
        if (rawPassword == null || stored == null) {
            return false;
        }
        String[] parts = stored.split("\\$");
        if (parts.length != 4 || !PREFIX.equals(parts[0])) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            byte[] actual = pbkdf2(rawPassword.toCharArray(), salt, iterations);
            return MessageDigest.isEqual(expected, actual);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Không thể băm mật khẩu", e);
        } finally {
            spec.clearPassword();
        }
    }
}
