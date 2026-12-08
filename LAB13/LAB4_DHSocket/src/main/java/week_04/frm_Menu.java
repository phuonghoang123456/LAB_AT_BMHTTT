package week_04;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Menu chính của Lab 4 - Diffie-Hellman và TCP Socket.
 * Giao diện viết bằng code Java thuần (không dùng NetBeans GUI Builder / file .form),
 * giữ đúng tên biến, tiêu đề và text mặc định trong hướng dẫn.
 * Đây là cửa sổ chính (exec.mainClass trong pom.xml), đóng thì thoát chương trình.
 */
public class frm_Menu extends JFrame {

    private JButton btn_alice;
    private JButton btn_bob;
    private JButton btn_descs;
    private JButton btn_server;
    private JButton btn_client;
    private JButton btn_sql;
    private JButton btn_history;

    public frm_Menu() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("LAB 4 - Diffie-Hellman và Socket");
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        JLabel lbl_title = new JLabel("LAB 4 - DIFFIE-HELLMAN VÀ TCP SOCKET");
        lbl_title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 20));
        JLabel lbl_hint = new JLabel("Chọn form cần mở (có thể mở nhiều form cùng lúc):");
        btn_alice = new JButton("4.1 Alice");
        btn_alice.addActionListener(e -> btn_aliceActionPerformed(e));
        btn_bob = new JButton("4.1 Bob");
        btn_bob.addActionListener(e -> btn_bobActionPerformed(e));
        btn_descs = new JButton("4.1 DESCS");
        btn_descs.addActionListener(e -> btn_descsActionPerformed(e));
        btn_server = new JButton("4.2 Socket Server");
        btn_server.addActionListener(e -> btn_serverActionPerformed(e));
        btn_client = new JButton("4.2 Socket Client");
        btn_client.addActionListener(e -> btn_clientActionPerformed(e));
        btn_sql = new JButton("Kết nối SQL Server");
        btn_sql.addActionListener(e -> btn_sqlActionPerformed(e));
        btn_history = new JButton("Xem lịch sử");
        btn_history.addActionListener(e -> btn_historyActionPerformed(e));

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; p.add(lbl_title, c);
        c.gridy = 1; p.add(lbl_hint, c);
        c.gridy = 2; p.add(btn_alice, c);
        c.gridy = 3; p.add(btn_bob, c);
        c.gridy = 4; p.add(btn_descs, c);
        c.gridy = 5; p.add(btn_server, c);
        c.gridy = 6; p.add(btn_client, c);
        c.gridy = 7; p.add(btn_sql, c);
        c.gridy = 8; p.add(btn_history, c);
        getContentPane().add(p);
        pack();
    }

    private void btn_aliceActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_Alice().setVisible(true);
    }

    private void btn_bobActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_Bob().setVisible(true);
    }

    private void btn_descsActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_DESCS().setVisible(true);
    }

    private void btn_serverActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_socket_Server().setVisible(true);
    }

    private void btn_clientActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_socket_Client().setVisible(true);
    }

    private void btn_sqlActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_KetNoiSQL().setVisible(true);
    }

    private void btn_historyActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_LichSu().setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_Menu().setVisible(true));
    }
}
