package week_04;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.net.Socket;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Bài 4.2 - Form Socket Client: Diffie-Hellman + AES-GCM qua TCP.
 * Giao diện viết bằng code Java thuần (không dùng NetBeans GUI Builder / file .form),
 * giữ đúng tên biến, tiêu đề và text mặc định trong hướng dẫn Lab 4.
 */
public class frm_socket_Client extends JFrame {

    private SocketProtocol.Channel channel;   // null = chưa kết nối

    private JTextField txt_host;
    private JTextField txt_port;
    private JButton btn_connect;
    private JButton btn_disconnect;
    private JTextArea txt_message;
    private JButton btn_send;
    private JTextArea txt_log;
    private JLabel lbl_status;

    public frm_socket_Client() {
        initComponents();
        setLocationRelativeTo(null);
        btn_send.setEnabled(false);
        btn_disconnect.setEnabled(false);
    }

    private void initComponents() {
        setTitle("Socket Client - DH + AES-GCM");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        JLabel lbl_title = new JLabel("TCP SOCKET CLIENT (DIFFIE-HELLMAN + AES-GCM)");
        lbl_title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        JLabel lbl_host = new JLabel("Server IP:");
        txt_host = new JTextField("127.0.0.1");
        JLabel lbl_port = new JLabel("Port:");
        txt_port = new JTextField("12345");
        btn_connect = new JButton("Connect");
        btn_connect.addActionListener(e -> btn_connectActionPerformed(e));
        btn_disconnect = new JButton("Disconnect");
        btn_disconnect.addActionListener(e -> btn_disconnectActionPerformed(e));
        JLabel lbl_message = new JLabel("Thông điệp:");
        txt_message = new JTextArea(3, 50);
        txt_message.setLineWrap(true);
        txt_message.setWrapStyleWord(true);
        btn_send = new JButton("Send to Server");
        btn_send.addActionListener(e -> btn_sendActionPerformed(e));
        JLabel lbl_log = new JLabel("Nhật ký phía Client:");
        txt_log = new JTextArea(3, 50);
        txt_log.setLineWrap(true);
        txt_log.setWrapStyleWord(true);
        txt_log.setEditable(false);
        lbl_status = new JLabel("Chưa kết nối.");

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 4; p.add(lbl_title, c);
        c.gridy = 1; c.gridwidth = 1; p.add(lbl_host, c);
        c.gridx = 1; p.add(txt_host, c);
        c.gridx = 2; p.add(lbl_port, c);
        c.gridx = 3; p.add(txt_port, c);
        c.gridx = 0; c.gridy = 2; p.add(btn_connect, c);
        c.gridx = 1; p.add(btn_disconnect, c);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 4; p.add(lbl_message, c);
        c.gridy = 4;
        JScrollPane sp_message = new JScrollPane(txt_message);
        sp_message.setPreferredSize(new java.awt.Dimension(640, 70));
        p.add(sp_message, c);
        c.gridy = 5; c.gridwidth = 1; p.add(btn_send, c);
        c.gridx = 0; c.gridy = 6; c.gridwidth = 4; p.add(lbl_log, c);
        c.gridy = 7;
        JScrollPane sp_log = new JScrollPane(txt_log);
        sp_log.setPreferredSize(new java.awt.Dimension(640, 130));
        p.add(sp_log, c);
        c.gridy = 8; p.add(lbl_status, c);
        getContentPane().add(p);
        pack();
    }

    private void btn_connectActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            String host = txt_host.getText().trim();
            int port = Integer.parseInt(txt_port.getText().trim());
            Socket socket = new Socket(host, port);
            channel = SocketProtocol.client(socket);          // bắt tay Diffie-Hellman
            txt_log.append("Đã kết nối " + host + ":" + port + " | vân tay khóa AES = " +
                    channel.keyFingerprint() + "\n");
            btn_connect.setEnabled(false);
            btn_send.setEnabled(true);
            btn_disconnect.setEnabled(true);
            lbl_status.setText("Đã kết nối. " + HistoryDao.tryInsert("Client", "CONNECT " + host + ":" +
                    port, "SUCCESS"));
        } catch (Exception ex) {
            HistoryDao.tryInsert("Client", "CONNECT", "FAIL");
            JOptionPane.showMessageDialog(this, "Không kết nối được (Server đã Start chưa?): " +
                    ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_sendActionPerformed(java.awt.event.ActionEvent evt) {
        String message = txt_message.getText();
        if (message.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy nhập thông điệp.");
            return;
        }
        try {
            String ciphertext = channel.send(message);
            txt_log.append("Đã gửi ciphertext: " + ciphertext + "\n");
            lbl_status.setText("Đã gửi " + message.length() + " ký tự. " +
                    HistoryDao.tryInsert("Client", "SEND", "SUCCESS"));
        } catch (Exception ex) {
            HistoryDao.tryInsert("Client", "SEND", "FAIL");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_disconnectActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            channel.close();
        } catch (Exception ex) {
            // bỏ qua lỗi khi đóng
        }
        channel = null;
        txt_log.append("Đã ngắt kết nối.\n");
        btn_connect.setEnabled(true);
        btn_send.setEnabled(false);
        btn_disconnect.setEnabled(false);
        lbl_status.setText("Đã ngắt kết nối. " + HistoryDao.tryInsert("Client", "DISCONNECT",
                "SUCCESS"));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_socket_Client().setVisible(true));
    }
}
