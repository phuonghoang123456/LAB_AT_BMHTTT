package week_04;

import java.math.BigInteger;
import java.net.BindException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyPair;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.swing.table.DefaultTableModel;

/**
 * HELPER KIỂM THỬ HEADLESS - KHÔNG CÓ TRONG PDF (tự thêm, như VerifyLab của Lab 3).
 * Chạy toàn bộ kiểm thử của Lab 4 mà không cần mở giao diện Swing:
 * DH ví dụ số nhỏ, DH 2048 thật, DES, AES-GCM, socket loopback thật và ghi lịch sử SQL Server.
 * Mỗi test in "[PASS] ..." hoặc "[FAIL] ...", cuối in tổng "PASS: x / FAIL: y".
 *
 * Cách chạy: java -cp target/classes:... week_04.VerifyLab
 * (trên VM này nên thêm -Djava.net.preferIPv4Stack=true; VerifyLab cũng tự đặt
 * thuộc tính này ở đầu hàm main trước khi dùng mạng.)
 * Kết nối SQL Server lấy từ biến môi trường LAB4_PORT (mặc định 1433) và LAB4_PASSWORD.
 * Nếu không có LAB4_PASSWORD thì phần kiểm thử SQL báo SKIP (không FAIL).
 * Mật khẩu KHÔNG được ghi cứng trong code.
 */
public final class VerifyLab {

    private static final List<String> LINES = new ArrayList<>();
    private static int passed = 0;
    private static int failed = 0;

    /** Vân tay khóa AES và các thông điệp server nhận được trong nhóm kiểm thử socket. */
    private static final List<String> SOCKET_FPS = Collections.synchronizedList(new ArrayList<>());
    private static final List<List<String>> SOCKET_MSGS = Collections.synchronizedList(new ArrayList<>());
    private static final List<String> SOCKET_ERRORS = Collections.synchronizedList(new ArrayList<>());
    private static final CountDownLatch SOCKET_DONE = new CountDownLatch(2);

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

    /** Đổi 1 ký tự ở giữa chuỗi (giữ nguyên tính hợp lệ của HEX/Base64) để thử chống sửa đổi. */
    private static String tamperOneChar(String s) {
        int mid = s.length() / 2;
        char c = s.charAt(mid);
        char r = (c == 'A') ? 'B' : 'A';
        return s.substring(0, mid) + r + s.substring(mid + 1);
    }

    public static void main(String[] args) throws Exception {
        // Ép JVM dùng ngăn xếp IPv4 trước mọi lần dùng mạng: JVM trong VM này mặc định
        // mở socket IPv6, khiến kết nối tới 127.0.0.1 không tới được ServerSocket IPv4
        // (client "kết nối" nhưng server không accept, đọc thì EOFException).
        // Trên máy Windows bình thường thì dòng này không làm thay đổi gì.
        System.setProperty("java.net.preferIPv4Stack", "true");

        LINES.add("===== VERIFY LAB 4 - Diffie-Hellman va Socket =====");
        LINES.add("Thoi gian: " + LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        System.out.println(LINES.get(0));
        System.out.println(LINES.get(1));

        // ---- (a) DH ví dụ số nhỏ: p = 23, g = 5, a = 6, b = 15 ----
        BigInteger p = BigInteger.valueOf(23);
        BigInteger g = BigInteger.valueOf(5);
        BigInteger a = BigInteger.valueOf(6);
        BigInteger b = BigInteger.valueOf(15);
        BigInteger pubA = g.modPow(a, p);
        BigInteger pubB = g.modPow(b, p);
        BigInteger kAlice = pubB.modPow(a, p);
        BigInteger kBob = pubA.modPow(b, p);
        check("DH vi du nho: A = g^a mod p = 8", pubA.equals(BigInteger.valueOf(8)), "A=" + pubA);
        check("DH vi du nho: B = g^b mod p = 19", pubB.equals(BigInteger.valueOf(19)), "B=" + pubB);
        check("DH vi du nho: K = B^a mod p = A^b mod p = 2",
                kAlice.equals(BigInteger.valueOf(2)) && kBob.equals(BigInteger.valueOf(2)),
                "K Alice=" + kAlice + ", K Bob=" + kBob);

        // ---- (b) DH 2048 thật ----
        KeyPair aliceKeys = null;
        KeyPair bobKeys = null;
        byte[] secretAlice = null;
        byte[] secretBob = null;
        try {
            aliceKeys = CryptoUtil.generateDhKeyPair();
            bobKeys = CryptoUtil.generateDhKeyPair(aliceKeys.getPublic());
            secretAlice = CryptoUtil.sharedSecret(aliceKeys.getPrivate(), bobKeys.getPublic());
            secretBob = CryptoUtil.sharedSecret(bobKeys.getPrivate(), aliceKeys.getPublic());
            check("DH 2048: bi mat chung 256 byte", secretAlice.length == 256,
                    secretAlice.length + " byte");
            check("DH 2048: sharedSecret hai ben bang nhau", Arrays.equals(secretAlice, secretBob), null);
            check("DH 2048: fingerprint hai ben bang nhau",
                    CryptoUtil.fingerprint(secretAlice).equals(CryptoUtil.fingerprint(secretBob)),
                    "fp=" + CryptoUtil.fingerprint(secretAlice));
            check("DH 2048: deriveDesKey hai ben bang nhau",
                    Arrays.equals(CryptoUtil.deriveDesKey(secretAlice), CryptoUtil.deriveDesKey(secretBob)),
                    "DES=" + CryptoUtil.toHex(CryptoUtil.deriveDesKey(secretAlice)));
        } catch (Exception ex) {
            check("DH 2048: chay khong loi", false, ex.toString());
        }

        // ---- (c) DES ----
        try {
            String desKey = CryptoUtil.toHex(CryptoUtil.deriveDesKey(secretAlice));
            String plainDes = "Hello DES Lab 4";
            String cipherDes = CryptoUtil.encryptDes(plainDes, desKey);
            check("DES roundtrip \"Hello DES Lab 4\"",
                    plainDes.equals(CryptoUtil.decryptDes(cipherDes, desKey)),
                    "ban ma " + cipherDes.length() + " ky tu Base64");
            String badKey = tamperOneChar(desKey);
            boolean keyTamperOk;
            String keyTamperDetail;
            try {
                String d = CryptoUtil.decryptDes(cipherDes, badKey);
                keyTamperOk = !plainDes.equals(d);
                keyTamperDetail = "giai ma ra ban ro khac (khong nem ngoai le)";
            } catch (Exception ex) {
                keyTamperOk = true;
                keyTamperDetail = ex.getClass().getSimpleName() + ": " + ex.getMessage();
            }
            check("DES sua 1 ky tu key HEX thi giai ma that bai", keyTamperOk, keyTamperDetail);
            String badCipherDes = tamperOneChar(cipherDes);
            boolean cipherTamperOk;
            String cipherTamperDetail;
            try {
                String d = CryptoUtil.decryptDes(badCipherDes, desKey);
                cipherTamperOk = !plainDes.equals(d);
                cipherTamperDetail = "giai ma ra ban ro khac (khong nem ngoai le)";
            } catch (Exception ex) {
                cipherTamperOk = true;
                cipherTamperDetail = ex.getClass().getSimpleName() + ": " + ex.getMessage();
            }
            check("DES sua 1 ky tu ciphertext Base64 thi giai ma that bai", cipherTamperOk, cipherTamperDetail);
        } catch (Exception ex) {
            check("DES: chay khong loi", false, ex.toString());
        }

        // ---- (d) AES-GCM ----
        try {
            byte[] aesAlice = CryptoUtil.deriveAesKey(secretAlice);
            byte[] aesBob = CryptoUtil.deriveAesKey(secretBob);
            check("AES-GCM: khoa AES 16 byte hai ben DH bang nhau",
                    aesAlice.length == 16 && Arrays.equals(aesAlice, aesBob),
                    "khoa " + aesAlice.length + " byte");
            String plainVi = "Xin chao Lab 4";
            String cipherVi = CryptoUtil.encryptAesGcm(plainVi, aesAlice);
            check("AES-GCM roundtrip \"Xin chao Lab 4\" (tieng Viet co dau)",
                    plainVi.equals(CryptoUtil.decryptAesGcm(cipherVi, aesBob)),
                    "ban ma " + cipherVi.length() + " ky tu Base64");
            String plainEn = "Hello AES Lab 4";
            String cipherEn = CryptoUtil.encryptAesGcm(plainEn, aesAlice);
            check("AES-GCM roundtrip \"Hello AES Lab 4\"",
                    plainEn.equals(CryptoUtil.decryptAesGcm(cipherEn, aesBob)), null);
            String badCipherAes = tamperOneChar(cipherVi);
            boolean aesTamperOk;
            String aesTamperDetail;
            try {
                String d = CryptoUtil.decryptAesGcm(badCipherAes, aesBob);
                aesTamperOk = !plainVi.equals(d);
                aesTamperDetail = "giai ma ra ban ro khac (khong nem ngoai le)";
            } catch (Exception ex) {
                aesTamperOk = true;
                aesTamperDetail = ex.getClass().getSimpleName() + ": " + ex.getMessage();
            }
            check("AES-GCM sua 1 ky tu ciphertext thi giai ma that bai", aesTamperOk, aesTamperDetail);
        } catch (Exception ex) {
            check("AES-GCM: chay khong loi", false, ex.toString());
        }

        // ---- (e) Socket loopback thật ----
        String fpClient1 = null;
        String fpClient2 = null;
        String socketError = null;
        int socketPort = SocketProtocol.DEFAULT_PORT;
        try {
            ServerSocket ss;
            try {
                ss = new ServerSocket(SocketProtocol.DEFAULT_PORT, 50, loopback());
            } catch (BindException ex) {
                ss = new ServerSocket(0, 50, loopback());   // cổng 12345 bận: dùng cổng ngẫu nhiên
            }
            socketPort = ss.getLocalPort();
            final ServerSocket serverSocket = ss;
            Thread serverThread = new Thread(() -> runSocketServer(serverSocket), "verifylab-server");
            serverThread.setDaemon(true);
            serverThread.start();
            try (Socket s = new Socket(loopback(), socketPort);
                 SocketProtocol.Channel ch = SocketProtocol.client(s)) {
                fpClient1 = ch.keyFingerprint();
                ch.send("Hello Server");
                ch.send("Xin chao Lab 4");
            }
            try (Socket s = new Socket(loopback(), socketPort);
                 SocketProtocol.Channel ch = SocketProtocol.client(s)) {
                fpClient2 = ch.keyFingerprint();
                ch.send("Xin chao lan 2");
            }
            if (!SOCKET_DONE.await(60, TimeUnit.SECONDS)) {
                socketError = "server khong nhan du 2 ket noi trong 60 giay";
            }
            serverThread.join(5000);
        } catch (Exception ex) {
            socketError = ex.toString();
        }
        String fpServer1 = SOCKET_FPS.size() > 0 ? SOCKET_FPS.get(0) : null;
        String fpServer2 = SOCKET_FPS.size() > 1 ? SOCKET_FPS.get(1) : null;
        List<String> msgs1 = SOCKET_MSGS.size() > 0 ? SOCKET_MSGS.get(0) : null;
        List<String> msgs2 = SOCKET_MSGS.size() > 1 ? SOCKET_MSGS.get(1) : null;
        String serverErrDetail = SOCKET_ERRORS.isEmpty() ? socketError
                : "loi server: " + String.join("; ", SOCKET_ERRORS);
        check("Socket loopback (cong " + socketPort + "): van tay khoa AES hai ben bang nhau",
                fpClient1 != null && fpClient1.equals(fpServer1),
                "client=" + fpClient1 + ", server=" + fpServer1
                        + (serverErrDetail == null ? "" : " | " + serverErrDetail));
        check("Socket loopback: server nhan dung \"Hello Server\"",
                msgs1 != null && msgs1.size() > 0 && "Hello Server".equals(msgs1.get(0)),
                "nhan duoc: " + msgs1);
        check("Socket loopback: server nhan dung \"Xin chao Lab 4\"",
                msgs1 != null && msgs1.size() > 1 && "Xin chao Lab 4".equals(msgs1.get(1)),
                "nhan duoc: " + msgs1);
        check("Socket loopback: ket noi lan 2 co van tay khoa moi (khac lan 1)",
                fpClient1 != null && fpClient2 != null && !fpClient1.equals(fpClient2),
                "lan 1=" + fpClient1 + ", lan 2=" + fpClient2);
        check("Socket loopback: ket noi lan 2 giai ma dung",
                msgs2 != null && msgs2.size() > 0 && "Xin chao lan 2".equals(msgs2.get(0))
                        && fpClient2 != null && fpClient2.equals(fpServer2),
                "nhan duoc: " + msgs2 + ", van tay client=" + fpClient2 + ", server=" + fpServer2);

        // ---- (f) SQL Server: dbo.EventHistory ----
        String dbPassword = System.getenv("LAB4_PASSWORD");
        if (dbPassword == null || dbPassword.isBlank()) {
            String skip = "[SKIP] SQL tests (chua dat LAB4_PASSWORD)";
            LINES.add(skip);
            System.out.println(skip);
        } else {
            int port = Integer.parseInt(envOr("LAB4_PORT", "1433"));
            try {
                DbConfig.set("127.0.0.1", port, "LAB4_DHSocket", "lab4_user", dbPassword.toCharArray());
                String test = DbConfig.test();
                check("SQL Server Test Connection", true, test);
                try {
                    HistoryDao.insert("VerifyLab", "VERIFY_RUN", "SUCCESS");
                    DefaultTableModel model = HistoryDao.loadLatest(5);
                    boolean found = false;
                    for (int r = 0; r < model.getRowCount(); r++) {
                        if ("VerifyLab".equals(model.getValueAt(r, 2))) {
                            found = true;
                            break;
                        }
                    }
                    check("SQL Server ghi lich su va doc lai (loadLatest 5 chua VerifyLab)", found,
                            "doc duoc " + model.getRowCount() + " dong");
                } catch (Exception ex) {
                    check("SQL Server ghi lich su va doc lai (loadLatest 5 chua VerifyLab)", false,
                            ex.getMessage());
                }
            } catch (Exception ex) {
                check("SQL Server Test Connection", false, ex.getMessage());
            }
        }

        String summary = "PASS: " + passed + " / FAIL: " + failed;
        LINES.add(summary);
        System.out.println(summary);

        Path evidence = evidencePath();
        try {
            Files.createDirectories(evidence.getParent());
            Files.write(evidence, LINES, StandardCharsets.UTF_8);
            System.out.println("Da ghi evidence: " + evidence);
        } catch (Exception ex) {
            System.out.println("Khong ghi duoc evidence: " + ex.getMessage());
        }
        if (failed > 0) {
            System.exit(1);
        }
    }

    /** Server kiểm thử: chấp nhận đúng 2 kết nối, bắt tay DH rồi nhận thông điệp tới khi client ngắt. */
    private static void runSocketServer(ServerSocket ss) {
        try {
            for (int i = 0; i < 2; i++) {
                Socket socket = ss.accept();
                try {
                    SocketProtocol.Channel ch = SocketProtocol.server(socket);
                    try {
                        SOCKET_FPS.add(ch.keyFingerprint());
                        List<String> msgs = new ArrayList<>();
                        try {
                            while (true) {
                                msgs.add(ch.receive());
                            }
                        } catch (java.io.EOFException eof) {
                            // client đã ngắt kết nối
                        }
                        SOCKET_MSGS.add(msgs);
                    } finally {
                        ch.close();
                    }
                } catch (Exception ex) {
                    SOCKET_ERRORS.add(ex.toString());
                } finally {
                    try {
                        socket.close();
                    } catch (Exception ignored) {
                    }
                    SOCKET_DONE.countDown();
                }
            }
        } catch (Exception ex) {
            SOCKET_ERRORS.add(ex.toString());
            while (SOCKET_DONE.getCount() > 0) {
                SOCKET_DONE.countDown();
            }
        } finally {
            try {
                ss.close();
            } catch (Exception ignored) {
            }
        }
    }

    private static String envOr(String name, String def) {
        String v = System.getenv(name);
        return (v == null || v.isBlank()) ? def : v;
    }

    /** Địa chỉ loopback IPv4 (127.0.0.1) dạng InetAddress, tránh JVM mở socket IPv6. */
    private static InetAddress loopback() throws Exception {
        return InetAddress.getByAddress(new byte[]{127, 0, 0, 1});
    }

    private static Path evidencePath() {
        String prop = System.getProperty("lab13.evidence");
        if (prop != null && !prop.isBlank()) {
            return Paths.get(prop);
        }
        // HOME (/home/hatch) chứ không phải user.home của JVM (/root khi chạy bằng root).
        String home = System.getenv("HOME");
        if (home == null || home.isBlank()) {
            home = System.getProperty("user.home");
        }
        return Paths.get(home, "workspace", "lab13-record", "verify-results.txt");
    }
}
