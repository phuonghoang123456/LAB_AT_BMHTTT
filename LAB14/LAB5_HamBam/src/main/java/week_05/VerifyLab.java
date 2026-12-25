package week_05;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.X509Certificate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * HELPER KIỂM THỬ HEADLESS - KHÔNG CÓ TRONG PDF (tự thêm, theo mẫu VerifyLab của LAB13).
 * Chạy toàn bộ kiểm thử của Lab 5 mà không cần mở giao diện Swing:
 * MD5/SHA theo Bảng 5.1, toàn vẹn tệp, chứng chỉ X.509 tự ký, BCrypt và ghi lịch sử SQL Server.
 * Mỗi test in "[PASS] ..." hoặc "[FAIL] ...", cuối in tổng "PASS: x / FAIL: y".
 *
 * Cách chạy: java -cp target/classes:... week_05.VerifyLab
 * (nên thêm -Djava.net.preferIPv4Stack=true; VerifyLab cũng tự đặt thuộc tính này
 * ở đầu hàm main trước khi dùng mạng.)
 * Kết nối SQL Server lấy từ biến môi trường LAB5_PORT (mặc định 14333) và LAB5_PASSWORD.
 * Nếu không có LAB5_PASSWORD thì phần kiểm thử SQL báo SKIP (không FAIL).
 * Mật khẩu KHÔNG được ghi cứng trong code.
 */
public final class VerifyLab {

    private static final List<String> LINES = new ArrayList<>();
    private static int passed = 0;
    private static int failed = 0;

    private VerifyLab() {
    }

    private static void check(String name, boolean ok, String detail) {
        String line = (ok ? "[PASS] " : "[FAIL] ") + name + (detail == null ? "" : " | " + detail);
        LINES.add(line);
        System.out.println(line);
        if (ok) {
            passed++;
        } else {
            failed++;
        }
    }

    public static void main(String[] args) throws Exception {
        // Ép JVM dùng ngăn xếp IPv4 trước mọi lần dùng mạng.
        System.setProperty("java.net.preferIPv4Stack", "true");

        LINES.add("===== VERIFY LAB 5 - Ham bam, chung chi X.509, BCrypt =====");
        LINES.add("Thoi gian: " + LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        System.out.println(LINES.get(0));
        System.out.println(LINES.get(1));

        // (a) MD5 / SHA theo Bang 5.1 cua PDF
        check("MD5(abc) dung gia tri chuan", MD5Util.md5("abc")
                .equals("900150983cd24fb0d6963f7d28e17f72"), MD5Util.md5("abc"));
        check("MD5(abc) dai 32 ky tu HEX", MD5Util.md5("abc").length() == 32, null);
        check("MD5(rong) dung gia tri chuan", MD5Util.md5("")
                .equals("d41d8cd98f00b204e9800998ecf8427e"), MD5Util.md5(""));
        check("SHA-1(abc) dung gia tri chuan", SHAUtil.sha1("abc")
                .equals("a9993e364706816aba3e25717850c26c9cd0d89d"), SHAUtil.sha1("abc"));
        check("SHA-1(abc) dai 40 ky tu HEX", SHAUtil.sha1("abc").length() == 40, null);
        check("SHA-256(abc) dung gia tri chuan", SHAUtil.sha256("abc")
                .equals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"), SHAUtil.sha256("abc"));
        check("SHA-256(abc) dai 64 ky tu HEX", SHAUtil.sha256("abc").length() == 64, null);
        String sha512abc = SHAUtil.sha512("abc");
        check("SHA-512(abc) bat dau ddaf35a193617aba", sha512abc.startsWith("ddaf35a193617aba"),
                sha512abc.substring(0, 16));
        check("SHA-512(abc) dai 128 ky tu HEX", sha512abc.length() == 128, null);
        check("Hieu ung tuyet lo: MD5(abc) != MD5(abd)",
                !MD5Util.md5("abc").equals(MD5Util.md5("abd")),
                MD5Util.md5("abd"));
        check("Hieu ung tuyet lo: SHA-256(abc) != SHA-256(abd)",
                !SHAUtil.sha256("abc").equals(SHAUtil.sha256("abd")), null);
        check("Van ban tieng Viet co dau: SHA-256 dai 64",
                SHAUtil.sha256("Hợp đồng số 01/2026").length() == 64, null);
        Path abcFile = Files.createTempFile("verifylab-abc-", ".txt");
        Files.writeString(abcFile, "abc", StandardCharsets.UTF_8);
        check("HashUtil.hashFile giong hashText (SHA-256)",
                HashUtil.hashFile(abcFile, "SHA-256").equals(SHAUtil.sha256("abc")), null);
        Files.deleteIfExists(abcFile);

        // (b) Toan ven tep: hopdong.txt theo PDF Bai 5.3
        Path hopdong = Files.createTempFile("hopdong-verify-", ".txt");
        String goc = "Hợp đồng số 01/2026. Bên A trả cho bên B 10.000.000 đồng.";
        Files.writeString(hopdong, goc, StandardCharsets.UTF_8);
        String fileHash = FileHashUtil.sha256(hopdong);
        check("File hash hopdong.txt dai 64 ky tu HEX", fileHash.length() == 64, fileHash);
        check("File hash bang sha256sum (HashUtil.hashFile)", fileHash.equals(HashUtil.hashFile(hopdong, "SHA-256")), null);
        Path side = FileHashUtil.saveHash(hopdong);
        check("Save Hash tao tep .sha256 canh tep goc", Files.exists(side), side.toString());
        check("Verify MATCH khi tep nguyen ven", FileHashUtil.verify(hopdong), null);
        Files.writeString(hopdong, "Hợp đồng số 01/2026. Bên A trả cho bên B 90.000.000 đồng.", StandardCharsets.UTF_8);
        check("Verify MISMATCH khi sua 10.000.000 -> 90.000.000", !FileHashUtil.verify(hopdong), null);
        Files.writeString(hopdong, goc, StandardCharsets.UTF_8);
        check("Verify MATCH lai khi sua tra ve nhu cu", FileHashUtil.verify(hopdong), null);
        Files.deleteIfExists(side);
        Files.deleteIfExists(hopdong);

        // (c) Chung chi X.509 tu ky theo PDF Bai 5.4
        X509Certificate cert = SSLUtil.generate("lab5.local", "Truong Dai hoc", "Khoa CNTT",
                "Ho Chi Minh", "Ho Chi Minh", "VN");
        boolean sigOk = false;
        try {
            cert.verify(cert.getPublicKey());
            sigOk = true;
        } catch (Exception ex) {
            sigOk = false;
        }
        check("Chung chi tu kiem tra chu ky dung (verify)", sigOk, null);
        check("Chung chi CN = lab5.local", cert.getSubjectX500Principal().getName().contains("CN=lab5.local"),
                cert.getSubjectX500Principal().getName());
        check("Issuer = Subject (tu ky)", cert.getIssuerX500Principal().getName()
                .equals(cert.getSubjectX500Principal().getName()), null);
        check("Thuat toan ky SHA256withRSA", "SHA256withRSA".equals(cert.getSigAlgName()), cert.getSigAlgName());
        check("Khoa cong khai RSA 2048 bit",
                "RSA".equals(cert.getPublicKey().getAlgorithm())
                        && ((java.security.interfaces.RSAPublicKey) cert.getPublicKey()).getModulus().bitLength() == 2048,
                cert.getPublicKey().getAlgorithm());
        long days = (cert.getNotAfter().getTime() - cert.getNotBefore().getTime()) / (24L * 3600 * 1000);
        check("Han chung chi 365 ngay", days == 365, days + " ngay");
        String pem = SSLUtil.toPem(cert);
        check("PEM bat dau -----BEGIN CERTIFICATE-----", pem.startsWith("-----BEGIN CERTIFICATE-----"), null);
        check("PEM ket thuc -----END CERTIFICATE-----", pem.trim().endsWith("-----END CERTIFICATE-----"), null);
        String fp = SSLUtil.fingerprint(cert);
        check("Fingerprint SHA-256 dai 64 ky tu HEX", fp.length() == 64, fp);
        check("Serial > 0", cert.getSerialNumber().signum() > 0, cert.getSerialNumber().toString(16));
        boolean cnEmptyFails = false;
        try {
            SSLUtil.generate("", "O", "OU", "L", "ST", "VN");
        } catch (IllegalArgumentException ex) {
            cnEmptyFails = true;
        }
        check("De trong CN bi tu choi", cnEmptyFails, null);
        boolean badCountryFails = false;
        try {
            SSLUtil.generate("lab5.local", "O", "OU", "L", "ST", "VNN");
        } catch (IllegalArgumentException ex) {
            badCountryFails = true;
        }
        check("C sai dinh dang (3 ky tu) bi tu choi", badCountryFails, null);

        // (d) BCrypt theo PDF Bai 5.5
        String pw = "MatKhau@123";
        String h1 = BCryptUtil.hash(pw);
        String h2 = BCryptUtil.hash(pw);
        check("BCrypt hash dai 60 ky tu", h1.length() == 60, h1);
        check("BCrypt hash bat dau $2a$12$", h1.startsWith("$2a$12$"), h1.substring(0, 7));
        check("Cung mat khau, 2 lan bam cho 2 chuoi khac nhau (salt moi)", !h1.equals(h2), null);
        check("Verify dung ca 2 hash", BCryptUtil.verify(pw, h1) && BCryptUtil.verify(pw, h2), null);
        check("Verify sai mat khau -> SAI", !BCryptUtil.verify("MatKhau@124", h1), null);
        boolean shortFails = false;
        try {
            BCryptUtil.hash("123");
        } catch (IllegalArgumentException ex) {
            shortFails = true;
        }
        check("Mat khau < 8 ky tu bi tu choi", shortFails, null);
        boolean badHashFails = false;
        try {
            BCryptUtil.verify(pw, "khong-phai-bcrypt");
        } catch (IllegalArgumentException ex) {
            badHashFails = true;
        }
        check("Chuoi hash khong hop le bi tu choi", badHashFails, null);

        // (e) SQL Server (chi chay khi co LAB5_PASSWORD; khong co thi SKIP, khong FAIL)
        String labPw = System.getenv("LAB5_PASSWORD");
        String labPort = System.getenv("LAB5_PORT");
        int port = 14333;
        if (labPort != null && !labPort.isBlank()) {
            try {
                port = Integer.parseInt(labPort.trim());
            } catch (NumberFormatException ex) {
                port = 14333;
            }
        }
        if (labPw == null || labPw.isBlank()) {
            System.out.println("[SKIP] SQL: chua dat LAB5_PASSWORD — bo qua kiem thu SQL (khong FAIL).");
        } else {
            try {
                DbConfig.set("127.0.0.1", port, "LAB5_HamBam", "lab5_user", labPw.toCharArray());
                String info = DbConfig.test();
                check("SQL Test Connection thanh cong (cong " + port + ")", info.contains("Kết nối thành công"), info);
                HistoryDao.insertDigest("MD5", "TEXT", null, MD5Util.md5("abc"));
                check("SQL insert + doc lai HashHistory", HistoryDao.loadLatest(5).getRowCount() >= 1,
                        HistoryDao.loadLatest(5).getRowCount() + " dong");
                String uname = "verifylab_" + System.currentTimeMillis();
                UserDao.register(uname, pw);
                check("SQL Register (UserDao) thanh cong", UserDao.login(uname, pw), uname);
                check("SQL Login sai mat khau -> false", !UserDao.login(uname, "MatKhau@124"), null);
                String certMsg = HistoryDao.tryInsertCertificate(cert);
                check("SQL insert CertificateHistory", certMsg.contains("Đã lưu"), certMsg);
            } catch (Exception ex) {
                check("SQL: " + ex.getMessage(), false, ex.toString());
            }
        }

        System.out.println("===== KET QUA: PASS " + passed + " / FAIL " + failed + " =====");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
