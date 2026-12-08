package week_01;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * HELPER KIỂM THỬ HEADLESS - KHÔNG CÓ TRONG PDF.
 * Chạy toàn bộ kiểm thử bắt buộc của Lab 1 (Bảng 1.1) mà không cần mở giao diện Swing:
 * 6 thuật toán (mã hóa đúng ciphertext, giải mã ngược ra đúng plaintext), các trường
 * hợp khóa sai phải báo lỗi đúng thông điệp mà không crash, 3 thí nghiệm tấn công
 * (mục 4D) và ghi/đọc lịch sử thật trên SQL Server (mục 3.6).
 *
 * Cách chạy (từ thư mục LAB1_MaHoaCoDien, sau khi mvn package):
 *   java -cp target/classes:target/dependency/* week_01.VerifyLab
 * Kết nối SQL Server lấy từ biến môi trường LAB1_SERVER (mặc định 127.0.0.1),
 * LAB1_PORT (mặc định 1433), LAB1_DATABASE (mặc định LAB1_MaHoaCoDien),
 * LAB1_USER (mặc định lab1_user), LAB1_PASSWORD. Nếu không có LAB1_PASSWORD
 * thì phần kiểm thử DB báo SKIP (không FAIL). Mật khẩu KHÔNG được ghi cứng trong code.
 */
public final class VerifyLab {

    private static final List<String> LINES = new ArrayList<>();
    private static int passed = 0;
    private static int failed = 0;

    private VerifyLab() {
    }

    private static void check(String name, boolean ok, String detail) {
        String line = (ok ? "PASS" : "FAIL") + " - " + name + (detail == null ? "" : " | " + detail);
        LINES.add(line);
        System.out.println(line);
        if (ok) {
            passed++;
        } else {
            failed++;
        }
    }

    /** Kiểm tra một khối mã hóa: ciphertext đúng + giải mã ngược đúng plaintext. */
    private static void checkVector(String name, String actualCipher, String expectedCipher,
            String actualPlain, String expectedPlain) {
        check(name + " encrypt", expectedCipher.equals(actualCipher),
                "expected=" + expectedCipher + " actual=" + actualCipher);
        check(name + " decrypt (round-trip)", expectedPlain.equals(actualPlain),
                "expected=" + expectedPlain + " actual=" + actualPlain);
    }

    /** Chạy một đoạn code và kiểm tra nó ném IllegalArgumentException đúng thông điệp. */
    private static void checkBadKey(String name, Runnable action, String expectedMessage) {
        try {
            action.run();
            check(name, false, "expected IllegalArgumentException('" + expectedMessage + "') but no exception");
        } catch (IllegalArgumentException ex) {
            check(name, expectedMessage.equals(ex.getMessage()),
                    "expected='" + expectedMessage + "' actual='" + ex.getMessage() + "'");
        } catch (Exception ex) {
            check(name, false, "wrong exception: " + ex);
        }
    }

    private static String env(String name, String def) {
        String v = System.getenv(name);
        return (v == null || v.isBlank()) ? def : v;
    }

    public static void main(String[] args) throws Exception {
        LINES.add("===== VERIFY LAB 1 - Ma hoa doi xung co dien =====");
        LINES.add("Thoi gian: " + LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        System.out.println(LINES.get(0));
        System.out.println(LINES.get(1));

        // ---- Bảng 1.1: 6 vector bắt buộc ----
        checkVector("1.1 Caesar HELLO/3",
                CaesarCipher.encrypt("HELLO", 3), "KHOOR",
                CaesarCipher.decrypt("KHOOR", 3), "HELLO");
        checkVector("1.2 Vigenere HELLO/KEY",
                VigenereCipher.encrypt("HELLO", "KEY"), "RIJVS",
                VigenereCipher.decrypt("RIJVS", "KEY"), "HELLO");
        checkVector("1.3 Rail Fence HELLO WORLD/3",
                RailFenceCipher.encrypt("HELLO WORLD", 3), "HOREL OLLWD",
                RailFenceCipher.decrypt("HOREL OLLWD", 3), "HELLO WORLD");
        checkVector("1.4 Playfair HELLOWORLD/KEYWORD",
                PlayfairCipher.encrypt("HELLOWORLD", "KEYWORD"), "GYIZSCOKCFBU",
                PlayfairCipher.decrypt("GYIZSCOKCFBU", "KEYWORD"), "HELXLOWORLDX");
        checkVector("1.5 Transposition BAOMAT/2,3,1",
                TranspositionCipher.encrypt("BAOMAT", TranspositionCipher.parseKey("2,3,1")), "AAOTBM",
                TranspositionCipher.decrypt("AAOTBM", TranspositionCipher.parseKey("2,3,1")), "BAOMAT");
        checkVector("1.6 Autokey HELLO/KEY",
                AutokeyCipher.encrypt("HELLO", "KEY"), "RIJSS",
                AutokeyCipher.decrypt("RIJSS", "KEY"), "HELLO");

        // ---- CipherTongHop: 6 thuật toán qua form tổng hợp ----
        check("3.x CipherTongHop Caesar", "KHOOR".equals(CipherTongHop.encrypt("Caesar", "HELLO", "3")),
                CipherTongHop.encrypt("Caesar", "HELLO", "3"));
        check("3.x CipherTongHop Vigenere", "RIJVS".equals(CipherTongHop.encrypt("Vigenere", "HELLO", "KEY")),
                CipherTongHop.encrypt("Vigenere", "HELLO", "KEY"));
        check("3.x CipherTongHop Rail Fence", "HOREL OLLWD".equals(CipherTongHop.encrypt("Rail Fence", "HELLO WORLD", "3")),
                CipherTongHop.encrypt("Rail Fence", "HELLO WORLD", "3"));
        check("3.x CipherTongHop Playfair", "GYIZSCOKCFBU".equals(CipherTongHop.encrypt("Playfair", "HELLOWORLD", "KEYWORD")),
                CipherTongHop.encrypt("Playfair", "HELLOWORLD", "KEYWORD"));
        check("3.x CipherTongHop Transposition", "AAOTBM".equals(CipherTongHop.encrypt("Transposition", "BAOMAT", "2,3,1")),
                CipherTongHop.encrypt("Transposition", "BAOMAT", "2,3,1"));
        check("3.x CipherTongHop Autokey", "RIJSS".equals(CipherTongHop.encrypt("Autokey", "HELLO", "KEY")),
                CipherTongHop.encrypt("Autokey", "HELLO", "KEY"));

        // ---- Khóa sai: phải báo lỗi đúng thông điệp, không crash ----
        checkBadKey("1.1 Caesar key 'abc' (qua CipherTongHop)",
                () -> CipherTongHop.encrypt("Caesar", "HELLO", "abc"),
                "Khóa Caesar phải là số nguyên, ví dụ 3.");
        checkBadKey("1.2 Vigenere key 'K3Y'",
                () -> VigenereCipher.encrypt("HELLO", "K3Y"),
                "Khóa Vigenere chỉ gồm A-Z.");
        checkBadKey("1.3 Rail Fence rails 1",
                () -> RailFenceCipher.encrypt("HELLO WORLD", 1),
                "Số hàng phải từ 2 đến 1000.");
        checkBadKey("1.4 Playfair key 'KEY WORD'",
                () -> PlayfairCipher.encrypt("HELLOWORLD", "KEY WORD"),
                "Khóa Playfair chỉ gồm A-Z.");
        checkBadKey("1.5 Transposition key '1,1,2'",
                () -> TranspositionCipher.parseKey("1,1,2"),
                "Khóa phải là hoán vị 1..m.");
        checkBadKey("1.6 Autokey key '123'",
                () -> AutokeyCipher.encrypt("HELLO", "123"),
                "Khóa Autokey chỉ gồm A-Z.");

        // ---- Mục 4D: 3 thí nghiệm tấn công bắt buộc ----
        String brute = AttackDemos.caesarBruteForce("KHOOR");
        check("4D.1 Brute force KHOOR -> k=3/HELLO",
                brute.contains("Kết luận: khóa k = 3, bản rõ = HELLO"),
                brute.substring(brute.lastIndexOf("Kết luận:")));
        String freq = AttackDemos.frequency("PHHW PH DIWHU WKH WRJD SDUWB");
        check("4D.2 Frequency: H xuat hien 5 lan (21.7%), tong 23 chu",
                freq.contains("H |  5 |  21.7 %") && freq.contains("Tổng số chữ: 23"),
                freq.replace("\n", " / "));
        String known = AttackDemos.knownPlaintext("HELLO", "RIJVS");
        check("4D.3 Known plaintext HELLO/RIJVS -> KEYKE", "KEYKE".equals(known), "key=" + known);

        // ---- Mục 3.6: ghi/đọc lịch sử thật trên SQL Server ----
        String dbPassword = System.getenv("LAB1_PASSWORD");
        if (dbPassword == null || dbPassword.isBlank()) {
            System.out.println("SKIP - DB history test (chua dat bien moi truong LAB1_PASSWORD)");
            LINES.add("SKIP - DB history test");
        } else {
            try {
                DbConfig.set(env("LAB1_SERVER", "127.0.0.1"),
                        Integer.parseInt(env("LAB1_PORT", "1433")),
                        env("LAB1_DATABASE", "LAB1_MaHoaCoDien"),
                        env("LAB1_USER", "lab1_user"),
                        dbPassword.toCharArray());
                String testInfo = DbConfig.test();
                check("3.6 DbConfig.test() ket noi SQL Server", testInfo.contains("LAB1_MaHoaCoDien"), testInfo);
                int before = 0;
                try (Connection con = DbConfig.open();
                     PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM dbo.history");
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        before = rs.getInt(1);
                    }
                }
                HistoryDao.insert("Caesar", "ENCRYPT", "HELLO", "KHOOR");
                int after = 0;
                String lastRow = "";
                try (Connection con = DbConfig.open();
                     PreparedStatement ps = con.prepareStatement(
                             "SELECT TOP (1) id, algorithm, operation, input_text, result_text "
                             + "FROM dbo.history ORDER BY id DESC");
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        lastRow = rs.getLong(1) + "|" + rs.getString(2) + "|" + rs.getString(3)
                                + "|" + rs.getString(4) + "|" + rs.getString(5);
                    }
                }
                try (Connection con = DbConfig.open();
                     PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM dbo.history");
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        after = rs.getInt(1);
                    }
                }
                check("3.6 HistoryDao.insert tang 1 dong", after == before + 1,
                        "before=" + before + " after=" + after);
                check("3.6 Dong moi nhat dung noi dung", lastRow.endsWith("Caesar|ENCRYPT|HELLO|KHOOR"),
                        lastRow);
            } catch (Exception ex) {
                check("3.6 DB history test", false, ex.toString());
            }
        }

        System.out.println("===== KET QUA: " + passed + " PASS, " + failed + " FAIL =====");
        LINES.add("===== KET QUA: " + passed + " PASS, " + failed + " FAIL =====");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
