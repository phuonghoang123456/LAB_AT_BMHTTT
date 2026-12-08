package week_02;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Menu chính của Lab 2 - Mã hóa đối xứng hiện đại.
 * Giao diện viết bằng code Java thuần (không dùng NetBeans GUI Builder / file .form),
 * giữ đúng tên biến, tiêu đề và text mặc định theo Bảng 2.11 trong hướng dẫn.
 * Đây là cửa sổ chính (exec.mainClass trong pom.xml), đóng thì thoát chương trình.
 */
public class frm_Menu extends JFrame {

    private JButton btn_des;
    private JButton btn_tripledes;
    private JButton btn_aes;
    private JButton btn_rc4;
    private JButton btn_twofish;
    private JButton btn_aesctr;
    private JButton btn_sql;
    private JButton btn_history;

    public frm_Menu() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("LAB 2 - Mã hóa đối xứng hiện đại");
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        JLabel lbl_title = new JLabel("LAB 2 - MÃ HÓA ĐỐI XỨNG HIỆN ĐẠI");
        lbl_title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 20));
        JLabel lbl_hint = new JLabel("Chọn một bài để mở form tương ứng:");
        btn_des = new JButton("2.1 DES");
        btn_des.addActionListener(e -> btn_desActionPerformed(e));
        btn_tripledes = new JButton("2.2 TripleDES");
        btn_tripledes.addActionListener(e -> btn_tripledesActionPerformed(e));
        btn_aes = new JButton("2.3 AES + Login");
        btn_aes.addActionListener(e -> btn_aesActionPerformed(e));
        btn_rc4 = new JButton("2.4 RC4");
        btn_rc4.addActionListener(e -> btn_rc4ActionPerformed(e));
        btn_twofish = new JButton("2.5 Twofish");
        btn_twofish.addActionListener(e -> btn_twofishActionPerformed(e));
        btn_aesctr = new JButton("2.6 Nâng cao - AES-CTR");
        btn_aesctr.addActionListener(e -> btn_aesctrActionPerformed(e));
        btn_sql = new JButton("Kết nối SQL Server");
        btn_sql.addActionListener(e -> btn_sqlActionPerformed(e));
        btn_history = new JButton("Xem lịch sử");
        btn_history.addActionListener(e -> btn_historyActionPerformed(e));
        JLabel lbl_note = new JLabel("Bài nâng cao 02 (AES-CBC) viết bằng Python: chạy tệp aes_cbc_gui.py.");

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; p.add(lbl_title, c);
        c.gridy = 1; p.add(lbl_hint, c);
        c.gridy = 2; p.add(btn_des, c);
        c.gridy = 3; p.add(btn_tripledes, c);
        c.gridy = 4; p.add(btn_aes, c);
        c.gridy = 5; p.add(btn_rc4, c);
        c.gridy = 6; p.add(btn_twofish, c);
        c.gridy = 7; p.add(btn_aesctr, c);
        c.gridy = 8; p.add(btn_sql, c);
        c.gridy = 9; p.add(btn_history, c);
        c.gridy = 10; p.add(lbl_note, c);
        getContentPane().add(p);
        pack();
    }

    private void btn_desActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_DES().setVisible(true);
    }

    private void btn_tripledesActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_TripleDES().setVisible(true);
    }

    private void btn_aesActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_AES().setVisible(true);
    }

    private void btn_rc4ActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_RC4().setVisible(true);
    }

    private void btn_twofishActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_Twofish().setVisible(true);
    }

    private void btn_aesctrActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_AES_CTR().setVisible(true);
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
