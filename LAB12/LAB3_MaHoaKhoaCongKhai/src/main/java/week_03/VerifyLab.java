package week_03;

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
import java.util.List;

/**
 * HELPER KIỂM THỬ HEADLESS - KHÔNG CÓ TRONG PDF.
 * Chạy toàn bộ kiểm thử của Lab 3 mà không cần mở giao diện Swing:
 * RSA 2048/3072, ECC, hệ mã lai RSA+AES, chữ ký ECDSA và ghi lịch sử SQL Server.
 *
 * Cách chạy: mvn -q exec:java ... hoặc
 *   java -cp target/classes:... week_03.VerifyLab
 * Kết nối SQL Server lấy từ biến môi trường LAB3_SERVER (mặc định 127.0.0.1),
 * LAB3_PORT (mặc định 1433), LAB3_DATABASE, LAB3_USER, LAB3_PASSWORD.
 * Nếu không có LAB3_PASSWORD thì phần kiểm thử DB báo SKIP (không FAIL).
 * Mật khẩu KHÔNG được ghi cứng trong code.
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

    /** Văn bản dài cố định dùng cho bài 3.4 (hơn 1000 ký tự). */
    public static String longText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Mật mã khóa công khai là nền tảng của an toàn thông tin hiện đại. ");
        sb.append("Mỗi người dùng sở hữu một cặp khóa gồm khóa công khai và khóa riêng có liên hệ toán học với nhau, ");
        sb.append("nhưng không thể suy ra khóa riêng từ khóa công khai. ");
        sb.append("Người gửi mã hóa dữ liệu bằng khóa công khai của người nhận, và chỉ khóa riêng của người nhận mới giải mã được. ");
        sb.append("Trong khi đó, chữ ký số dùng khóa riêng để ký và khóa công khai để xác minh, ");
        sb.append("đảm bảo tính xác thực và toàn vẹn của thông điệp. ");
        sb.append("Tuy nhiên, mã hóa khóa công khai rất chậm và chỉ mã hóa được dữ liệu ngắn, ");
        sb.append("vì vậy trong thực tế người ta kết hợp RSA với AES trong hệ mã lai: ");
        sb.append("AES mã hóa dữ liệu dài một cách nhanh chóng, còn RSA chỉ mã hóa khóa AES. ");
        sb.append("Đường cong elliptic (ECC) mang lại mức an toàn tương đương RSA với khóa ngắn hơn nhiều: ");
        sb.append("khóa ECC 256 bit an toàn tương đương khóa RSA 3072 bit. ");
        sb.append("Cơ chế ECIES kết hợp ECDH để tạo bí mật chung, HKDF để dẫn xuất khóa, ");
        sb.append("và AES-GCM để bảo vệ dữ liệu kèm theo khả năng phát hiện bản mã bị chỉnh sửa. ");
        sb.append("Mọi thao tác mã hóa, giải mã, ký và xác minh trong bài thực hành này đều được ghi lại ");
        sb.append("vào bảng lịch sử trên SQL Server để phục vụ kiểm tra và truy vết sau này. ");
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        LINES.add("===== VERIFY LAB 3 - Ma hoa khoa cong khai =====");
        LINES.add("Thoi gian: " + LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        System.out.println(LINES.get(0));
        System.out.println(LINES.get(1));

        // ---- Bài 3.1 / 3.2: RSA ----
        for (int bits : new int[] {2048, 3072}) {
            RSACipher rsa = new RSACipher();
            long t0 = System.nanoTime();
            rsa.generateKeys(bits);
            long ms = Math.round((System.nanoTime() - t0) / 1e6);
            int expectedLimit = bits == 2048 ? 190 : 318;
            int expectedCipherLen = bits == 2048 ? 344 : 512;
            check("RSA-" + bits + " gioi han ban ro", rsa.maxPlaintextBytes() == expectedLimit,
                    "gioi han=" + rsa.maxPlaintextBytes() + " byte (ky vong " + expectedLimit + ")");
            String c1 = rsa.encrypt("HELLO RSA");
            String c2 = rsa.encrypt("HELLO RSA");
            check("RSA-" + bits + " encrypt/decrypt HELLO RSA",
                    "HELLO RSA".equals(rsa.decrypt(c1)),
                    "tao khoa " + ms + " ms, ban ma " + c1.length() + " ky tu (ky vong " + expectedCipherLen + ")");
            check("RSA-" + bits + " OAEP ngau nhien (2 lan ma hoa khac nhau)",
                    !c1.equals(c2) && "HELLO RSA".equals(rsa.decrypt(c2)), null);
            try {
                rsa.encrypt("X".repeat(expectedLimit + 1));
                check("RSA-" + bits + " ban ro vuot gioi han bi tu choi", false, "khong nem ngoai le");
            } catch (IllegalArgumentException ex) {
                check("RSA-" + bits + " ban ro vuot gioi han bi tu choi", true, ex.getMessage());
            }
        }

        // ---- Bài 3.3: ECC ----
        ECCCipher ecc = new ECCCipher();
        ecc.generateKeys();
        String eccCipher = ecc.encrypt("HELLO ECC");
        check("ECC encrypt/decrypt HELLO ECC", "HELLO ECC".equals(ecc.decrypt(eccCipher)),
                "khoa cong khai " + ecc.getPublicKeyBase64().length() + " ky tu Base64, ban ma " + eccCipher.length() + " ky tu");
        ECCCipher wrongEcc = new ECCCipher();
        wrongEcc.generateKeys();
        try {
            wrongEcc.decrypt(eccCipher);
            check("ECC giai ma bang khoa sai that bai", false, "khong nem ngoai le");
        } catch (Exception ex) {
            check("ECC giai ma bang khoa sai that bai", true, ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
        // Save/Load keys: nạp lại đúng cặp khóa thì giải mã được bản mã cũ
        ECCCipher reloaded = new ECCCipher();
        reloaded.loadKeys(ecc.getPublicKeyBase64(), ecc.getPrivateKeyBase64());
        check("ECC Save/Load Keys (nap lai cap khoa) giai ma dung",
                "HELLO ECC".equals(reloaded.decrypt(eccCipher)), null);

        // ---- Bài 3.4: Hệ mã lai RSA + AES ----
        String longPlain = longText();
        check("Van ban dai dung cho kiem thu > 1000 ky tu", longPlain.length() > 1000,
                "do dai=" + longPlain.length() + " ky tu");
        RSA_AES_Cipher hybrid = new RSA_AES_Cipher();
        hybrid.generateKeys();
        String hybridCipher = hybrid.encrypt(longPlain);
        check("RSA-AES encrypt/decrypt van ban dai", longPlain.equals(hybrid.decrypt(hybridCipher)),
                "ban ma " + hybridCipher.length() + " ky tu Base64");
        int mid = hybridCipher.length() / 2;
        char replaced = hybridCipher.charAt(mid) == 'A' ? 'B' : 'A';
        String tampered = hybridCipher.substring(0, mid) + replaced + hybridCipher.substring(mid + 1);
        try {
            hybrid.decrypt(tampered);
            check("RSA-AES sua 1 ky tu ban ma thi giai ma that bai", false, "khong nem ngoai le");
        } catch (Exception ex) {
            check("RSA-AES sua 1 ky tu ban ma thi giai ma that bai", true,
                    ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }

        // ---- Bài 3.5: Chữ ký số ECDSA ----
        ECCSignature ecdsa = new ECCSignature();
        ecdsa.generateKeys();
        String sig = ecdsa.sign("THONG DIEP A");
        check("ECDSA ky THONG DIEP A va xac minh VALID", ecdsa.verify("THONG DIEP A", sig),
                "chu ky " + sig.length() + " ky tu Base64");
        check("ECDSA sua thong diep thanh THONG DIEP B -> INVALID", !ecdsa.verify("THONG DIEP B", sig), null);
        ECCSignature other = new ECCSignature();
        other.generateKeys();
        check("ECDSA doi khoa xac minh -> INVALID", !other.verify("THONG DIEP A", sig), null);

        // ---- Tích hợp SQL Server: dbo.History ----
        String dbPassword = System.getenv("LAB3_PASSWORD");
        if (dbPassword == null || dbPassword.isBlank()) {
            String skip = "SKIP - Kiem thu SQL Server (chua dat bien moi truong LAB3_PASSWORD)";
            LINES.add(skip);
            System.out.println(skip);
        } else {
            String server = envOr("LAB3_SERVER", "127.0.0.1");
            int port = Integer.parseInt(envOr("LAB3_PORT", "1433"));
            String database = envOr("LAB3_DATABASE", "LAB3_MaHoaKhoaCongKhai");
            String user = envOr("LAB3_USER", "lab3_user");
            try {
                DbConfig.set(server, port, database, user, dbPassword.toCharArray());
                String test = DbConfig.test();
                check("SQL Server Test Connection", true, test);
                int before = countHistory();
                String[][] ops = {
                    {"RSA", "ENCRYPT"}, {"RSA", "DECRYPT"},
                    {"ECC", "ENCRYPT"}, {"ECC", "DECRYPT"},
                    {"RSA-AES", "ENCRYPT"}, {"RSA-AES", "DECRYPT"},
                    {"ECDSA", "SIGN"}, {"ECDSA", "VERIFY"}
                };
                for (String[] op : ops) {
                    HistoryDao.tryInsert(op[0], op[1], 9, true);
                }
                int after = countHistory();
                check("SQL Server ghi lich su (8 dong moi)", after - before == 8,
                        "truoc=" + before + ", sau=" + after);
                check("SQL Server doc lai lich su (loadLatest)", HistoryDao.loadLatest(5).getRowCount() > 0, null);
            } catch (Exception ex) {
                check("SQL Server Test Connection", false, ex.getMessage());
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
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM dbo.History");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static Path evidencePath() {
        String prop = System.getProperty("lab12.evidence");
        if (prop != null && !prop.isBlank()) {
            return Paths.get(prop);
        }
        // HOME (/home/hatch) chứ không phải user.home của JVM (/root khi chạy bằng root).
        String home = System.getenv("HOME");
        if (home == null || home.isBlank()) {
            home = System.getProperty("user.home");
        }
        return Paths.get(home, "workspace", "AT-BMHTTT", "LAB12", "Evidence", "verify-results.txt");
    }
}
