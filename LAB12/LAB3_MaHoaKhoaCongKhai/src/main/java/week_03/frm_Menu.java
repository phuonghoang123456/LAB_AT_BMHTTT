package week_03;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Menu chính của Lab 3 - Mã hóa khóa công khai.
 * Giao diện viết bằng code Java thuần (không dùng NetBeans GUI Builder / file .form),
 * giữ đúng tên biến, tiêu đề và text mặc định trong hướng dẫn.
 * Đây là cửa sổ chính (exec.mainClass trong pom.xml), đóng thì thoát chương trình.
 */
public class frm_Menu extends JFrame {

    private JButton btn_rsa;
    private JButton btn_ecc;
    private JButton btn_rsaaes;
    private JButton btn_signature;
    private JButton btn_sql;
    private JButton btn_history;

    public frm_Menu() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("LAB 3 - Mã hóa khóa công khai");
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        JLabel lbl_title = new JLabel("LAB 3 - MÃ HÓA KHÓA CÔNG KHAI");
        lbl_title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 20));
        JLabel lbl_hint = new JLabel("Chọn một bài để mở form tương ứng (bài 3.1 chạy RSADemo.java bằng Run File):");
        btn_rsa = new JButton("3.2 RSA (Swing)");
        btn_rsa.addActionListener(e -> btn_rsaActionPerformed(e));
        btn_ecc = new JButton("3.3 ECC");
        btn_ecc.addActionListener(e -> btn_eccActionPerformed(e));
        btn_rsaaes = new JButton("3.4 RSA + AES");
        btn_rsaaes.addActionListener(e -> btn_rsaaesActionPerformed(e));
        btn_signature = new JButton("3.5 Chữ ký ECDSA");
        btn_signature.addActionListener(e -> btn_signatureActionPerformed(e));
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
        c.gridy = 2; p.add(btn_rsa, c);
        c.gridy = 3; p.add(btn_ecc, c);
        c.gridy = 4; p.add(btn_rsaaes, c);
        c.gridy = 5; p.add(btn_signature, c);
        c.gridy = 6; p.add(btn_sql, c);
        c.gridy = 7; p.add(btn_history, c);
        getContentPane().add(p);
        pack();
    }

    private void btn_rsaActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_RSA().setVisible(true);
    }

    private void btn_eccActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_ECC().setVisible(true);
    }

    private void btn_rsaaesActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_RSA_AES().setVisible(true);
    }

    private void btn_signatureActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_ECC_Signature().setVisible(true);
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
