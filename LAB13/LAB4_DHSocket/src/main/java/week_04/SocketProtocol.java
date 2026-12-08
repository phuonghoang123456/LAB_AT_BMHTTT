package week_04;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.security.KeyPair;
import java.security.PublicKey;

/**
 * Giao thức socket của Lab 4:
 * 1) Server gửi khóa công khai DH (Base64); 2) Client tạo cặp khóa cùng p, g rồi gửi khóa công khai của mình;
 * 3) Hai bên tự tính bí mật chung -> khóa AES; 4) Mỗi bản tin sau đó được mã hóa AES-GCM.
 * Mỗi bản tin gửi bằng writeUTF / đọc bằng readUTF (tối đa ~16 000 byte).
 */
public final class SocketProtocol {

    public static final int DEFAULT_PORT = 12345;

    private SocketProtocol() {
    }

    /** Kênh đã thiết lập khóa: send() mã hóa rồi gửi, receive() nhận rồi giải mã. */
    public static final class Channel implements AutoCloseable {

        private final Socket socket;
        private final DataInputStream in;
        private final DataOutputStream out;
        private final byte[] key;
        /** Bản mã của bản tin vừa nhận (để hiện lên màn hình Server). */
        public String lastCiphertext;

        private Channel(Socket socket, DataInputStream in, DataOutputStream out, byte[] key) {
            this.socket = socket;
            this.in = in;
            this.out = out;
            this.key = key;
        }

        public synchronized String send(String message) throws Exception {
            if (message.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 16000) {
                throw new IllegalArgumentException("Thông điệp quá dài (> 16 000 byte).");
            }
            String c = CryptoUtil.encryptAesGcm(message, key);
            out.writeUTF(c);
            out.flush();
            return c;
        }

        /** Chờ và nhận một bản tin; ném EOFException khi bên kia ngắt kết nối. */
        public String receive() throws Exception {
            lastCiphertext = in.readUTF();
            return CryptoUtil.decryptAesGcm(lastCiphertext, key);
        }

        public String keyFingerprint() throws Exception {
            return CryptoUtil.fingerprint(key);
        }

        @Override
        public void close() throws java.io.IOException {
            socket.close();
        }
    }

    /** Phía Server: gọi ngay sau khi accept() được một client. */
    public static Channel server(Socket socket) throws Exception {
        DataInputStream in = new DataInputStream(socket.getInputStream());
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());
        socket.setSoTimeout(15000);                       // chờ bắt tay tối đa 15 giây
        KeyPair kp = CryptoUtil.generateDhKeyPair();
        out.writeUTF(CryptoUtil.toBase64(kp.getPublic().getEncoded()));
        out.flush();
        PublicKey clientPub = CryptoUtil.importPublicKey(CryptoUtil.fromBase64(in.readUTF()));
        byte[] secret = CryptoUtil.sharedSecret(kp.getPrivate(), clientPub);
        socket.setSoTimeout(0);
        return new Channel(socket, in, out, CryptoUtil.deriveAesKey(secret));
    }

    /** Phía Client: gọi ngay sau khi new Socket(host, port) thành công. */
    public static Channel client(Socket socket) throws Exception {
        DataInputStream in = new DataInputStream(socket.getInputStream());
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());
        socket.setSoTimeout(15000);
        PublicKey serverPub = CryptoUtil.importPublicKey(CryptoUtil.fromBase64(in.readUTF()));
        KeyPair kp = CryptoUtil.generateDhKeyPair(serverPub);
        out.writeUTF(CryptoUtil.toBase64(kp.getPublic().getEncoded()));
        out.flush();
        byte[] secret = CryptoUtil.sharedSecret(kp.getPrivate(), serverPub);
        socket.setSoTimeout(0);
        return new Channel(socket, in, out, CryptoUtil.deriveAesKey(secret));
    }
}
