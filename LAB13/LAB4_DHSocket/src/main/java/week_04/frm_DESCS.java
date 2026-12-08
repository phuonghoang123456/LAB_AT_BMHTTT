package week_04;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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
 * Bài 4.1 - Form DESCS: mã hóa DES bằng khóa chung Diffie-Hellman.
 * Giao diện viết bằng code Java thuần (không dùng NetBeans GUI Builder / file .form),
 * giữ đúng tên biến, tiêu đề và text mặc định trong hướng dẫn Lab 4.
 * Khóa DES nạp từ tệp A.txt (Alice) hoặc B.txt (Bob) trong thư mục data_lab4.
 */
public class frm_DESCS extends JFrame {

    private JTextField txt_key;
    private JButton btn_alicekey;
    private JButton btn_bobkey;
    private JTextArea txt_plaintext;
    private JTextArea txt_ciphertext;
    private JButton btn_encrypt;
    private JButton btn_decrypt;
    private JButton btn_save;
    private JButton btn_open;
    private JLabel lbl_status;

    public frm_DESCS() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("DESCS - DES với khóa Diffie-Hellman");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        JLabel lbl_title = new JLabel("MÃ HÓA DES BẰNG KHÓA CHUNG DIFFIE-HELLMAN");
        lbl_title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        JLabel lbl_key = new JLabel("Key (HEX):");
        txt_key = new JTextField(16);
        btn_alicekey = new JButton("Open Alice's Key");
        btn_alicekey.addActionListener(e -> btn_alicekeyActionPerformed(e));
        btn_bobkey = new JButton("Open Bob's Key");
        btn_bobkey.addActionListener(e -> btn_bobkeyActionPerformed(e));
        JLabel lbl_plaintext = new JLabel("Plaintext:");
        txt_plaintext = new JTextArea(3, 50);
        txt_plaintext.setLineWrap(true);
        txt_plaintext.setWrapStyleWord(true);
        JLabel lbl_ciphertext = new JLabel("Ciphertext:");
        txt_ciphertext = new JTextArea(3, 50);
        txt_ciphertext.setLineWrap(true);
        txt_ciphertext.setWrapStyleWord(true);
        btn_encrypt = new JButton("Encrypt");
        btn_encrypt.addActionListener(e -> btn_encryptActionPerformed(e));
        btn_decrypt = new JButton("Decrypt");
        btn_decrypt.addActionListener(e -> btn_decryptActionPerformed(e));
        btn_save = new JButton("Save to File");
        btn_save.addActionListener(e -> btn_saveActionPerformed(e));
        btn_open = new JButton("Open File");
        btn_open.addActionListener(e -> btn_openActionPerformed(e));
        lbl_status = new JLabel("Bấm Open Alice's Key hoặc Open Bob's Key.");

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 4; p.add(lbl_title, c);
        c.gridy = 1; c.gridwidth = 1; p.add(lbl_key, c);
        c.gridx = 1; c.gridwidth = 3; p.add(txt_key, c);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 1; p.add(btn_alicekey, c);
        c.gridx = 1; p.add(btn_bobkey, c);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 4; p.add(lbl_plaintext, c);
        c.gridy = 4;
        JScrollPane sp_plaintext = new JScrollPane(txt_plaintext);
        sp_plaintext.setPreferredSize(new java.awt.Dimension(600, 70));
        p.add(sp_plaintext, c);
        c.gridy = 5; p.add(lbl_ciphertext, c);
        c.gridy = 6;
        JScrollPane sp_ciphertext = new JScrollPane(txt_ciphertext);
        sp_ciphertext.setPreferredSize(new java.awt.Dimension(600, 70));
        p.add(sp_ciphertext, c);
        c.gridy = 7; c.gridwidth = 1; p.add(btn_encrypt, c);
        c.gridx = 1; p.add(btn_decrypt, c);
        c.gridx = 2; p.add(btn_save, c);
        c.gridx = 3; p.add(btn_open, c);
        c.gridx = 0; c.gridy = 8; c.gridwidth = 4; p.add(lbl_status, c);
        getContentPane().add(p);
        pack();
    }

    private void btn_alicekeyActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            txt_key.setText(LocalExchange.loadText("A.txt"));
            lbl_status.setText("Đã nạp khóa DES của Alice từ A.txt.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_bobkeyActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            txt_key.setText(LocalExchange.loadText("B.txt"));
            lbl_status.setText("Đã nạp khóa DES của Bob từ B.txt.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_encryptActionPerformed(java.awt.event.ActionEvent evt) {
        String plaintext = txt_plaintext.getText();
        try {
            txt_ciphertext.setText(CryptoUtil.encryptDes(plaintext, txt_key.getText()));
            lbl_status.setText("Đã mã hóa DES. " + HistoryDao.tryInsert("DESCS", "ENCRYPT", "SUCCESS"));
        } catch (Exception ex) {
            HistoryDao.tryInsert("DESCS", "ENCRYPT", "FAIL");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_decryptActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            txt_plaintext.setText(CryptoUtil.decryptDes(txt_ciphertext.getText(), txt_key.getText()));
            lbl_status.setText("Đã giải mã DES. " + HistoryDao.tryInsert("DESCS", "DECRYPT",
                    "SUCCESS"));
        } catch (Exception ex) {
            HistoryDao.tryInsert("DESCS", "DECRYPT", "FAIL");
            JOptionPane.showMessageDialog(this, "Giải mã thất bại (sai khóa hoặc bản mã hỏng): " +
                    ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_saveActionPerformed(java.awt.event.ActionEvent evt) {
        String path = FileTextIO.saveText(this, txt_ciphertext, "descs_ciphertext.txt");
        if (path != null) {
            lbl_status.setText("Đã lưu: " + path);
        }
    }

    private void btn_openActionPerformed(java.awt.event.ActionEvent evt) {
        String path = FileTextIO.openText(this, txt_ciphertext);
        if (path != null) {
            lbl_status.setText("Đã mở: " + path);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_DESCS().setVisible(true));
    }
}
