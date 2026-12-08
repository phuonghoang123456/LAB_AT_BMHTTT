package week_04;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Bài 4.2 - Form Socket Server: Diffie-Hellman + AES-GCM qua TCP.
 * Server chạy ở luồng nền (ServerWorker) để giao diện không bị treo.
 * Giao diện viết bằng code Java thuần (không dùng NetBeans GUI Builder / file .form),
 * giữ đúng tên biến, tiêu đề và text mặc định trong hướng dẫn Lab 4.
 */
public class frm_socket_Server extends JFrame {

    private ServerWorker worker;     // server chạy ở luồng nền

    private JTextField txt_port;
    private JButton btn_start;
    private JButton btn_stop;
    private JTextArea txt_log;
    private JLabel lbl_status;

    public frm_socket_Server() {
        initComponents();
        setLocationRelativeTo(null);
        btn_stop.setEnabled(false);
    }

    private void initComponents() {
        setTitle("Socket Server - DH + AES-GCM");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        JLabel lbl_title = new JLabel("TCP SOCKET SERVER (DIFFIE-HELLMAN + AES-GCM)");
        lbl_title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        JLabel lbl_port = new JLabel("Port:");
        txt_port = new JTextField("12345");
        btn_start = new JButton("Start");
        btn_start.addActionListener(e -> btn_startActionPerformed(e));
        btn_stop = new JButton("Stop");
        btn_stop.addActionListener(e -> btn_stopActionPerformed(e));
        JLabel lbl_log = new JLabel("Nhật ký: bản mã nhận được và bản rõ sau khi giải mã");
        txt_log = new JTextArea(3, 50);
        txt_log.setLineWrap(true);
        txt_log.setWrapStyleWord(true);
        txt_log.setEditable(false);
        lbl_status = new JLabel("Server chưa chạy.");

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 4; p.add(lbl_title, c);
        c.gridy = 1; c.gridwidth = 1; p.add(lbl_port, c);
        c.gridx = 1; p.add(txt_port, c);
        c.gridx = 2; p.add(btn_start, c);
        c.gridx = 3; p.add(btn_stop, c);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 4; p.add(lbl_log, c);
        c.gridy = 3;
        JScrollPane sp_log = new JScrollPane(txt_log);
        sp_log.setPreferredSize(new java.awt.Dimension(640, 260));
        p.add(sp_log, c);
        c.gridy = 4; p.add(lbl_status, c);
        getContentPane().add(p);
        pack();
    }

    /** Thêm một dòng vào ô nhật ký (an toàn khi gọi từ luồng nền). */
    private void log(String line) {
        SwingUtilities.invokeLater(() -> txt_log.append(line + "\n"));
    }

    private void btn_startActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            int port = Integer.parseInt(txt_port.getText().trim());
            worker = new ServerWorker(port, this::log);
            worker.start();
            btn_start.setEnabled(false);
            btn_stop.setEnabled(true);
            lbl_status.setText("Đang chạy ở cổng " + port + ". " + HistoryDao.tryInsert("Server", "START "
                    + port, "SUCCESS"));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không mở được cổng: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_stopActionPerformed(java.awt.event.ActionEvent evt) {
        if (worker != null) {
            worker.stop();
        }
        btn_start.setEnabled(true);
        btn_stop.setEnabled(false);
        lbl_status.setText("Đã dừng server. " + HistoryDao.tryInsert("Server", "STOP", "SUCCESS"));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_socket_Server().setVisible(true));
    }
}
