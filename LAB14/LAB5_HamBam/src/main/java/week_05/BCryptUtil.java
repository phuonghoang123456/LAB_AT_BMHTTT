package week_05;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Bài 5.5 - Băm mật khẩu bằng BCrypt (thư viện jBCrypt). Mỗi lần băm sinh SALT NGẪU NHIÊN mới,
 * nên cùng một mật khẩu cho ra các chuỗi băm khác nhau; cost 12 = 2^12 vòng lặp (chậm có chủ ý).
 * Chuỗi băm dạng $2a$12$&lt;22 ký tự salt&gt;&lt;31 ký tự hash&gt; - dài 60 ký tự.
 */
public final class BCryptUtil {

    public static final int COST = 12;

    private BCryptUtil() {
    }

    public static String hash(String password) {
        if (password.length() < 8) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 8 ký tự.");
        }
        return BCrypt.hashpw(password, BCrypt.gensalt(COST));
    }

    public static boolean verify(String password, String hash) {
        if (hash == null || !hash.startsWith("$2")) {
            throw new IllegalArgumentException("Chuỗi BCrypt không hợp lệ (phải bắt đầu bằng $2).");
        }
        return BCrypt.checkpw(password, hash);
    }
}
