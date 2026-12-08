package week_02;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * HELPER KIỂM THỬ HEADLESS - KHÔNG CÓ TRONG PDF.
 * Chạy toàn bộ kiểm thử bắt buộc của Lab 2 (Bảng 2.1) mà không cần mở giao diện Swing:
 * DES, TripleDES, AES-GCM (+ Register/Login SQL Server), RC4, Twofish, AES-CTR,
 * AES-CBC Python (--self-test) và ghi lịch sử vào dbo.crypto_history.
 *
 * Cách chạy (từ thư mục LAB2_MaHoaHienDai, sau khi mvn package):
 *   java -cp target/classes:target/dependency/* week_02.VerifyLab
 *   (xem README.md để lấy đúng classpath đầy đủ)
 * Kết nối SQL Server lấy từ biến môi trường LAB2_SERVER (mặc định 127.0.0.1),
 * LAB2_PORT (mặc định 1433), LAB2_DATABASE, LAB2_USER, LAB2_PASSWORD.
 * Tài khoản ứng dụng kiểm thử lấy từ LAB2_APP_USER (mặc định sinhvien01) và
 * LAB2_APP_PASSWORD. Nếu không có LAB2_PASSWORD thì phần kiểm thử DB báo SKIP
 * (không FAIL). Mật khẩu KHÔNG được ghi cứng trong code.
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

    /** Văn bản dài cố định dùng cho kiểm thử AES-CTR (hơn 1000 ký tự). */
    public static String longText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Mã hóa đối xứng hiện đại là nền tảng của an toàn thông tin. ");
        sb.append("DES từng là chuẩn mã hóa dữ liệu, nhưng khóa 56 bit của nó ngày nay đã quá ngắn và có thể bị vét cạn. ");
        sb.append("TripleDES chạy DES ba lần để tăng độ dài khóa lên 24 byte, song vẫn chậm và đã bị NIST ngừng khuyến nghị. ");
        sb.append("AES trở thành chuẩn mã khối hiện nay với khối 16 byte và khóa 128, 192 hoặc 256 bit. ");
        sb.append("Chế độ GCM vừa mã hóa vừa tạo tag xác thực để phát hiện bản mã bị sửa đổi. ");
        sb.append("Chế độ CTR biến AES thành mã dòng, không cần đệm nên bản mã dài đúng bằng bản rõ. ");
        sb.append("RC4 là mã dòng cổ điển, sinh keystream rồi XOR với dữ liệu, nhưng đã bị cấm trong TLS vì điểm yếu thống kê. ");
        sb.append("Twofish là một trong năm ứng viên chung kết cuộc thi chọn AES, dùng khối 16 byte và khóa tới 256 bit. ");
        sb.append("Mọi thao tác mã hóa, giải mã, đăng ký và đăng nhập trong bài thực hành này đều được ghi lại ");
        sb.append("vào bảng lịch sử trên SQL Server để phục vụ kiểm tra và truy vết sau này. ");
        sb.append("Khóa và IV ngẫu nhiên giúp cùng một bản rõ mã hóa hai lần cho hai bản mã khác nhau, ");
        sb.append("nhờ đó kẻ tấn công không thể nhận ra hai thông điệp giống nhau chỉ bằng cách nhìn bản mã. ");
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        LINES.add("===== VERIFY LAB 2 - Ma hoa doi xung hien dai =====");
        LINES.add("Thoi gian: " + LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        System.out.println(LINES.get(0));
        System.out.println(LINES.get(1));

        String plain = "Xin chào Lab 2 - Mã hóa hiện đại!";

        // ---- Bài 2.1: DES ----
        String desC1 = DESCipher.encrypt(plain, "12345678");
        String desC2 = DESCipher.encrypt(plain, "12345678");
        check("2.1 DES round-trip Decrypt(Encrypt(x)) = x",
                plain.equals(DESCipher.decrypt(desC1, "12345678")),
                "ban ma " + desC1.length() + " ky tu Base64");
        check("2.1 DES IV ngau nhien (2 lan Encrypt ra 2 ban ma khac nhau)", !desC1.equals(desC2), null);
        try {
            DESCipher.encrypt(plain, "1234");
            check("2.1 DES key sai do dai (4 ky tu) bi tu choi", false, "khong nem ngoai le");
        } catch (IllegalArgumentException ex) {
            check("2.1 DES key sai do dai (4 ky tu) bi tu choi", true, ex.getMessage());
        }

        // ---- Bài 2.2: TripleDES ----
        String key24 = "123456789012345678901234";
        String tdesC = TripleDESCipher.encrypt(plain, key24);
        check("2.2 TripleDES round-trip Decrypt(Encrypt(x)) = x",
                plain.equals(TripleDESCipher.decrypt(tdesC, key24)),
                "ban ma " + tdesC.length() + " ky tu Base64");
        try {
            TripleDESCipher.encrypt(plain, key24.substring(0, 23));
            check("2.2 TripleDES key 23 ky tu bi tu choi", false, "khong nem ngoai le");
        } catch (IllegalArgumentException ex) {
            check("2.2 TripleDES key 23 ky tu bi tu choi", true, ex.getMessage());
        }

        // ---- Bài 2.3: AES-GCM (phần không cần DB) ----
        String aesKey = "MatKhauAES@2026";
        String aesC = AESCipher.encrypt(plain, aesKey);
        check("2.3 AES-GCM round-trip Decrypt(Encrypt(x)) = x",
                plain.equals(AESCipher.decrypt(aesC, aesKey)),
                "ban ma " + aesC.length() + " ky tu Base64");
        int mid = aesC.length() / 2;
        char replaced = aesC.charAt(mid) == 'A' ? 'B' : 'A';
        String tampered = aesC.substring(0, mid) + replaced + aesC.substring(mid + 1);
        try {
            AESCipher.decrypt(tampered, aesKey);
            check("2.3 AES-GCM sua 1 ky tu ciphertext thi giai ma that bai (GCM tag)", false, "khong nem ngoai le");
        } catch (Exception ex) {
            check("2.3 AES-GCM sua 1 ky tu ciphertext thi giai ma that bai (GCM tag)", true,
                    ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }

        // ---- Bài 2.4: RC4 ----
        String rc4 = RC4Cipher.encrypt("Plaintext", "Key");
        check("2.4 RC4 Plaintext/Key -> BBF316E8D940AF0AD3", "BBF316E8D940AF0AD3".equals(rc4), "ket qua=" + rc4);
        check("2.4 RC4 decrypt dung", "Plaintext".equals(RC4Cipher.decrypt(rc4, "Key")), null);

        // ---- Bài 2.5: Twofish ----
        String tfKey = "Twofish@Lab2";
        String tfIv = TwofishCipher.newIv();
        check("2.5 Twofish Generate IV ra 32 ky tu HEX", tfIv.length() == 32 && tfIv.matches("[0-9A-F]{32}"),
                "IV=" + tfIv);
        String tfC = TwofishCipher.encrypt(plain, tfKey, tfIv);
        check("2.5 Twofish round-trip voi IV co dinh", plain.equals(TwofishCipher.decrypt(tfC, tfKey, tfIv)),
                "ban ma " + tfC.length() + " ky tu Base64");
        Path tfFile = Files.createTempFile("twofish_ciphertext", ".txt");
        Files.writeString(tfFile, TwofishCipher.toFile(tfIv, tfC), StandardCharsets.UTF_8);
        String[] tfParts = TwofishCipher.fromFile(Files.readString(tfFile, StandardCharsets.UTF_8));
        check("2.5 Twofish Save File roi Open File khoi phuc duoc IV + decrypt dung",
                tfIv.equals(tfParts[0]) && plain.equals(TwofishCipher.decrypt(tfParts[1], tfKey, tfParts[0])),
                "tep=" + tfFile);

        // ---- Bài 2.6 (Java): AES-CTR ----
        String ctrKey = AESCTRCipher.newKey();
        String ctrNonce = AESCTRCipher.newNonce();
        String ctrC = AESCTRCipher.encrypt(plain, ctrKey, ctrNonce);
        check("2.6 AES-CTR round-trip", plain.equals(AESCTRCipher.decrypt(ctrC, ctrKey, ctrNonce)), null);
        int cipherBytes = Base64.getDecoder().decode(ctrC).length;
        int plainBytes = plain.getBytes(StandardCharsets.UTF_8).length;
        check("2.6 AES-CTR do dai ban ma (byte) = do dai ban ro (khong dem)",
                cipherBytes == plainBytes, "ban ma=" + cipherBytes + " byte, ban ro=" + plainBytes + " byte");
        String longPlain = longText();
        check("2.6 AES-CTR van ban dai dung cho kiem thu > 1000 ky tu", longPlain.length() > 1000,
                "do dai=" + longPlain.length() + " ky tu");
        check("2.6 AES-CTR round-trip van ban dai",
                longPlain.equals(AESCTRCipher.decrypt(AESCTRCipher.encrypt(longPlain, ctrKey, ctrNonce), ctrKey, ctrNonce)),
                null);

        // ---- Bài 2.6 (Python): AES-CBC --self-test ----
        String pyApp = System.getenv("LAB2_PYTHON_APP");
        if (pyApp == null || pyApp.isBlank()) {
            pyApp = Paths.get("..", "LAB2_Python", "aes_cbc_gui.py").toAbsolutePath().toString();
        }
        try {
            Process proc = new ProcessBuilder("python3", pyApp, "--self-test")
                    .redirectErrorStream(true).start();
            String out = new String(proc.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            int code = proc.waitFor();
            check("2.6 AES-CBC Python --self-test in SELF-TEST OK", code == 0 && out.contains("SELF-TEST OK"),
                    out.trim());
        } catch (Exception ex) {
            check("2.6 AES-CBC Python --self-test in SELF-TEST OK", false, ex.getMessage());
        }

        // ---- Tích hợp SQL Server: Register/Login AES + dbo.crypto_history ----
        String dbPassword = System.getenv("LAB2_PASSWORD");
        if (dbPassword == null || dbPassword.isBlank()) {
            String skip = "SKIP - Kiem thu SQL Server (chua dat bien moi truong LAB2_PASSWORD)";
            LINES.add(skip);
            System.out.println(skip);
        } else {
            String server = envOr("LAB2_SERVER", "127.0.0.1");
            int port = Integer.parseInt(envOr("LAB2_PORT", "1433"));
            String database = envOr("LAB2_DATABASE", "LAB2_MaHoaHienDai");
            String user = envOr("LAB2_USER", "lab2_user");
            String appUser = envOr("LAB2_APP_USER", "sinhvien01");
            String appPassword = envOr("LAB2_APP_PASSWORD", null);
            try {
                DbConfig.set(server, port, database, user, dbPassword.toCharArray());
                String test = DbConfig.test();
                check("SQL Server Test Connection", true, test);
                if (appPassword == null || appPassword.isBlank()) {
                    String skip = "SKIP - Register/Login AES (chua dat bien moi truong LAB2_APP_PASSWORD)";
                    LINES.add(skip);
                    System.out.println(skip);
                } else {
                    try {
                        UserDao.register(appUser, appPassword.toCharArray());
                        check("2.3 AES Register tai khoan " + appUser, true, "tai khoan moi");
                    } catch (IllegalArgumentException ex) {
                        check("2.3 AES Register tai khoan " + appUser, ex.getMessage().contains("đã tồn tại"),
                                "da ton tai tu truoc, dung tiep tai khoan nay: " + ex.getMessage());
                    }
                    boolean loggedIn = UserDao.login(appUser, appPassword.toCharArray());
                    String ticket = loggedIn ? UserDao.newTicket() : "";
                    check("2.3 AES Login thanh cong, Ticket 32 ky tu HEX",
                            loggedIn && ticket.length() == 32 && ticket.matches("[0-9A-F]{32}"),
                            "ticket=" + ticket);
                    check("2.3 AES bang app_users co " + appUser, countUsers(appUser) >= 1, null);
                }
                int before = countHistory();
                HistoryDao.insert("DES", "ENCRYPT", null, plain.length(), desC1.length());
                HistoryDao.insert("AES", "ENCRYPT", envOr("LAB2_APP_USER", "sinhvien01"), plain.length(), aesC.length());
                HistoryDao.insert("RC4", "ENCRYPT", null, 9, rc4.length());
                int after = countHistory();
                check("Bonus ghi lich su vao dbo.crypto_history (3 dong moi)", after - before == 3,
                        "truoc=" + before + ", sau=" + after);
                check("Bonus doc lai lich su (loadLatest)", HistoryDao.loadLatest(5).getRowCount() > 0, null);
            } catch (Exception ex) {
                String hint = "";
                if (ex.getMessage() != null && ex.getMessage().contains("unexpected pre-login response")) {
                    hint = " (co the do sandbox chan ket noi JDBC truc tiep cua Java - xem README muc Han che)";
                }
                check("SQL Server Test Connection", false, ex.getMessage() + hint);
            }
        }

        String summary = String.format("===== KET QUA: %d PASS, %d FAIL =====", passed, failed);
        LINES.add(summary);
        System.out.println(summary);

        Path evidence = evidencePath();
        try {
            Files.createDirectories(evidence.getParent());
            Files.write(evidence, LINES, StandardCharsets.UTF_8);
            System.out.println("Da ghi evidence: " + evidence);
        } catch (IOException ex) {
            System.out.println("Khong ghi duoc evidence: " + ex.getMessage());
        }
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static String envOr(String name, String def) {
        String v = System.getenv(name);
        return (v == null || v.isBlank()) ? def : v;
    }

    private static int countHistory() throws Exception {
        try (Connection con = DbConfig.open();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM dbo.crypto_history");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static int countUsers(String username) throws Exception {
        try (Connection con = DbConfig.open();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM dbo.app_users WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static Path evidencePath() {
        String prop = System.getProperty("lab11.evidence");
        if (prop != null && !prop.isBlank()) {
            return Paths.get(prop);
        }
        return Paths.get(System.getProperty("user.home"), "workspace", "AT-BMHTTT", "LAB11", "Evidence", "verify-results.txt");
    }
}
