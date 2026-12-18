package vn.classic.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.*;
import java.util.*;

public final class Password {
    // CẤU HÌNH BĂM — Số vòng PBKDF2 và nguồn sinh salt ngẫu nhiên.
    private static final int ITERATIONS = 600_000;
    private static final SecureRandom RANDOM = new SecureRandom();
    private Password() {}

    // PHẦN 1 — ĐĂNG KÝ/ĐỔI MẬT KHẨU: tạo salt 16 byte và chuỗi băm để lưu database.
    // Định dạng lưu: pbkdf2$số vòng$salt Base64$giá trị băm Base64. Băm không phải mã hóa để giải mã lại.
    public static String hash(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return "pbkdf2$" + ITERATIONS + "$" + Base64.getEncoder().encodeToString(salt) + "$"
            + Base64.getEncoder().encodeToString(derive(password, salt, ITERATIONS));
    }

    // PHẦN 2 — ĐĂNG NHẬP: đọc salt/số vòng từ chuỗi đã lưu và tính lại để kiểm tra mật khẩu.
    public static boolean matches(String password, String stored) {
        if (stored == null || stored.startsWith("!")) return false;
        try {
            String[] parts = stored.split("\\$");
            // Kiểm tra định dạng PBKDF2 hiện tại; so sánh kết quả bằng MessageDigest.isEqual.
            if (parts.length == 4 && parts[0].equals("pbkdf2")) {
                int iterations = Integer.parseInt(parts[1]);
                if (iterations < 10_000 || iterations > 1_000_000) return false;
                return MessageDigest.isEqual(Base64.getDecoder().decode(parts[3]),
                    derive(password, Base64.getDecoder().decode(parts[2]), iterations));
            }
            // Hỗ trợ chuỗi băm cũ hai thành phần; service nâng định dạng sau khi xác thực thành công.
            if (parts.length == 2) {
                byte[] salt = Base64.getDecoder().decode(parts[0]);
                byte[] expected = Base64.getDecoder().decode(parts[1]);
                for (int iterations : new int[]{600_000, 210_000, 120_000, 65_536}) {
                    if (MessageDigest.isEqual(expected, derive(password, salt, iterations))) return true;
                }
            }
            return false;
        } catch (IllegalArgumentException e) { return false; }
    }

    // PHẦN 3 — TÍNH GIÁ TRỊ BĂM: dùng PBKDF2WithHmacSHA256, kết quả dài 256 bit.
    // Dọn dữ liệu mật khẩu trong PBEKeySpec sau khi tính xong.
    private static byte[] derive(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
        finally { spec.clearPassword(); }
    }
}
