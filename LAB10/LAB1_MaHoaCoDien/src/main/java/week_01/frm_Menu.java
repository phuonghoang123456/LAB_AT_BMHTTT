package week_01;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Form menu chính LAB 1 - Mã hóa đối xứng cổ điển (Phần 5 PDF LAB1).
 * Giao diện viết bằng code Java thuần (không dùng NetBeans GUI Builder / file .form).
 */
public class frm_Menu extends JFrame {

    private JButton btn_caesar;
    private JButton btn_vigenere;
    private JButton btn_railfence;
    private JButton btn_playfair;
    private JButton btn_transposition;
    private JButton btn_autokey;
    private JButton btn_tonghop;
    private JButton btn_tancong;
    private JButton btn_sql;

    public frm_Menu() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("LAB 1 - Mã hóa đối xứng cổ điển");
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        JLabel lbl_title = new JLabel("LAB 1 - MÃ HÓA ĐỐI XỨNG CỔ ĐIỂN");
        lbl_title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 20));
        JLabel lbl_hint = new JLabel("Chọn một bài để mở form tương ứng:");
        btn_caesar = new JButton("1.1 Caesar");
        btn_caesar.addActionListener(e -> btn_caesarActionPerformed(e));
        btn_vigenere = new JButton("1.2 Vigenère");
        btn_vigenere.addActionListener(e -> btn_vigenereActionPerformed(e));
        btn_railfence = new JButton("1.3 Rail Fence");
        btn_railfence.addActionListener(e -> btn_railfenceActionPerformed(e));
        btn_playfair = new JButton("1.4 Playfair");
        btn_playfair.addActionListener(e -> btn_playfairActionPerformed(e));
        btn_transposition = new JButton("1.5 Transposition");
        btn_transposition.addActionListener(e -> btn_transpositionActionPerformed(e));
        btn_autokey = new JButton("1.6 Autokey");
        btn_autokey.addActionListener(e -> btn_autokeyActionPerformed(e));
        btn_tonghop = new JButton("Nâng cao 01 - Tổng hợp");
        btn_tonghop.addActionListener(e -> btn_tonghopActionPerformed(e));
        btn_tancong = new JButton("Nâng cao 02 - Tấn công");
        btn_tancong.addActionListener(e -> btn_tancongActionPerformed(e));
        btn_sql = new JButton("Kết nối SQL Server");
        btn_sql.addActionListener(e -> btn_sqlActionPerformed(e));
        JLabel lbl_note = new JLabel("Mỗi form mở ra là một cửa sổ riêng; đóng form con không làm tắt chương trình.");

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; p.add(lbl_title, c);
        c.gridy = 1; p.add(lbl_hint, c);
        c.gridwidth = 1;
        JButton[] buttons = {btn_caesar, btn_vigenere, btn_railfence, btn_playfair,
            btn_transposition, btn_autokey, btn_tonghop, btn_tancong, btn_sql};
        for (int i = 0; i < buttons.length; i++) {
            c.gridx = 0; c.gridy = 2 + i; c.gridwidth = 2;
            p.add(buttons[i], c);
        }
        c.gridy = 11; p.add(lbl_note, c);
        getContentPane().add(p);
        pack();
        setMinimumSize(new Dimension(660, getHeight()));
    }

    private void btn_caesarActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_Caesar().setVisible(true);
    }

    private void btn_vigenereActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_Vigenere().setVisible(true);
    }

    private void btn_railfenceActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_RailFence().setVisible(true);
    }

    private void btn_playfairActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_Playfair().setVisible(true);
    }

    private void btn_transpositionActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_Transposition().setVisible(true);
    }

    private void btn_autokeyActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_Autokey().setVisible(true);
    }

    private void btn_tonghopActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_TongHop().setVisible(true);
    }

    private void btn_tancongActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_TanCong().setVisible(true);
    }

    private void btn_sqlActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_KetNoiSQL().setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_Menu().setVisible(true));
    }
}
