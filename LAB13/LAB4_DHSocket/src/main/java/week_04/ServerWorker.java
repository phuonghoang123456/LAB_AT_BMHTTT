package week_04;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.function.Consumer;

/**
 * Chạy server socket ở LUỒNG NỀN để giao diện frm_socket_Server không bị treo.
 * Mọi thông báo được gửi về form qua hàm log (form tự đưa vào JTextArea).
 */
public final class ServerWorker {

    private final int port;
    private final Consumer<String> log;
    private ServerSocket serverSocket;
    private volatile boolean running;

    public ServerWorker(int port, Consumer<String> log) {
        this.port = port;
        this.log = log;
    }

    public void start() throws Exception {
        serverSocket = new ServerSocket(port);       // lỗi ngay nếu cổng đang bị chương trình khác dùng
        running = true;
        Thread t = new Thread(this::loop, "server-" + port);
        t.setDaemon(true);
        t.start();
        log.accept("Server đang nghe cổng " + port + ". Chờ client...");
    }

    public void stop() {
        running = false;
        try {
            serverSocket.close();                   // làm accept() thoát ra
        } catch (Exception ignored) {
        }
    }

    public boolean isRunning() {
        return running;
    }

    private void loop() {
        while (running) {
            try (Socket socket = serverSocket.accept(); SocketProtocol.Channel ch = SocketProtocol.server(socket)) {
                log.accept("Client kết nối: " + socket.getRemoteSocketAddress() + " | vân tay khóa AES = " + ch.keyFingerprint());
                HistoryDao.tryInsert("Server", "ACCEPT " + socket.getRemoteSocketAddress(), "SUCCESS");
                while (true) {
                    String plain = ch.receive();
                    log.accept("Ciphertext: " + ch.lastCiphertext);
                    log.accept("Plaintext : " + plain);
                    HistoryDao.tryInsert("Server", "RECEIVE", "SUCCESS");
                }
            } catch (java.io.EOFException ex) {
                log.accept("Client đã ngắt kết nối.");
                HistoryDao.tryInsert("Server", "CLIENT_DISCONNECT", "SUCCESS");
            } catch (Exception ex) {
                if (running) {
                    log.accept("Lỗi: " + ex.getMessage());
                }
            }
        }
        log.accept("Server đã dừng.");
    }
}
