package week_05;

/** Bài 5.2 - Họ SHA: SHA-1 (160 bit, đã lỗi thời), SHA-256 (256 bit), SHA-512 (512 bit). */
public final class SHAUtil {

    private SHAUtil() {
    }

    public static String sha1(String text) throws Exception {
        return HashUtil.hashText(text, "SHA-1");
    }

    public static String sha256(String text) throws Exception {
        return HashUtil.hashText(text, "SHA-256");
    }

    public static String sha512(String text) throws Exception {
        return HashUtil.hashText(text, "SHA-512");
    }
}
