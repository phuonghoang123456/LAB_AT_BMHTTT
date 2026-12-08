package week_03;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Bài 3.2 - Mật mã RSA với giao diện Swing.
 * Giao diện viết bằng code Java thuần (không dùng NetBeans GUI Builder / file .form),
 * giữ đúng tên biến, tiêu đề và text mặc định trong hướng dẫn.
 */
public class frm_RSA extends JFrame {

    /** Đối tượng RSA giữ cặp khóa trong suốt thời gian form mở. */
    private final RSACipher rsa = new RSACipher();

    private JComboBox<String> cbo_bits;
    private JButton btn_generate;
    private JLabel lbl_keyinfo;
    private JTextArea txt_plaintext;
    private JTextArea txt_ciphertext;
    private JButton btn_encrypt;
    private JButton btn_decrypt;
    private JLabel lbl_status;

    public frm_RSA() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("RSA Cipher");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        JLabel lbl_title = new JLabel("MẬT MÃ RSA (OAEP - SHA-256)");
        lbl_title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        JLabel lbl_bits = new JLabel("Key size:");
        cbo_bits = new JComboBox<>(new String[] {"2048", "3072"});
        btn_generate = new JButton("Generate Keys");
        btn_generate.addActionListener(e -> btn_generateActionPerformed(e));
        lbl_keyinfo = new JLabel("Chưa có khóa.");
        JLabel lbl_plain = new JLabel("Plaintext:");
        txt_plaintext = new JTextArea(2, 40);
        txt_plaintext.setLineWrap(true);
        txt_plaintext.setWrapStyleWord(true);
        JLabel lbl_cipher = new JLabel("Ciphertext:");
        txt_ciphertext = new JTextArea(3, 40);
        txt_ciphertext.setLineWrap(true);
        txt_ciphertext.setWrapStyleWord(true);
        btn_encrypt = new JButton("Encrypt");
        btn_encrypt.addActionListener(e -> btn_encryptActionPerformed(e));
        btn_decrypt = new JButton("Decrypt");
        btn_decrypt.addActionListener(e -> btn_decryptActionPerformed(e));
        lbl_status = new JLabel("Bấm Generate Keys để tạo cặp khóa.");

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 3; p.add(lbl_title, c);
        c.gridy = 1; c.gridwidth = 1; p.add(lbl_bits, c);
        c.gridx = 1; p.add(cbo_bits, c);
        c.gridx = 2; p.add(btn_generate, c);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 3; p.add(lbl_keyinfo, c);
        c.gridy = 3; p.add(lbl_plain, c);
        c.gridy = 4; p.add(new JScrollPane(txt_plaintext), c);
        c.gridy = 5; p.add(lbl_cipher, c);
        c.gridy = 6; p.add(new JScrollPane(txt_ciphertext), c);
        c.gridy = 7; c.gridwidth = 1; p.add(btn_encrypt, c);
        c.gridx = 1; p.add(btn_decrypt, c);
        c.gridx = 0; c.gridy = 8; c.gridwidth = 3; p.add(lbl_status, c);
        getContentPane().add(p);
        pack();
    }

    private void btn_generateActionPerformed(java.awt.event.ActionEvent evt) {
        int bits = Integer.parseInt((String) cbo_bits.getSelectedItem());
        try {
            long start = System.currentTimeMillis();
            rsa.generateKeys(bits);
            long ms = System.currentTimeMillis() - start;
            lbl_keyinfo.setText("RSA-" + bits + ": tạo khóa " + ms + " ms, tối đa " + rsa.maxPlaintextBytes() + " byte");
            lbl_status.setText("Đã tạo cặp khóa. Khóa công khai dùng để mã hóa, khóa riêng để giải mã.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không tạo được khóa: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_encryptActionPerformed(java.awt.event.ActionEvent evt) {
        String plaintext = txt_plaintext.getText();
        if (plaintext.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy nhập Plaintext trước khi mã hóa.");
            return;
        }
        try {
            String ciphertext = rsa.encrypt(plaintext);
            txt_ciphertext.setText(ciphertext);
            txt_ciphertext.setCaretPosition(0);
            lbl_status.setText("Đã mã hóa RSA (" + ciphertext.length() + " ký tự Base64). "
                    + HistoryDao.tryInsert("RSA", "ENCRYPT", plaintext.length(), true));
        } catch (Exception ex) {
            HistoryDao.tryInsert("RSA", "ENCRYPT", plaintext.length(), false);
            JOptionPane.showMessageDialog(this, "Mã hóa thất bại: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_decryptActionPerformed(java.awt.event.ActionEvent evt) {
        String ciphertext = txt_ciphertext.getText();
        if (ciphertext.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy nhập Ciphertext trước khi giải mã.");
            return;
        }
        try {
            String plaintext = rsa.decrypt(ciphertext);
            txt_plaintext.setText(plaintext);
            txt_plaintext.setCaretPosition(0);
            lbl_status.setText("Đã giải mã RSA. " + HistoryDao.tryInsert("RSA", "DECRYPT", ciphertext.length(), true));
        } catch (Exception ex) {
            HistoryDao.tryInsert("RSA", "DECRYPT", ciphertext.length(), false);
            lbl_status.setText("Giải mã RSA THẤT BẠI (sai khóa hoặc bản mã bị sửa).");
            JOptionPane.showMessageDialog(this, "Giải mã thất bại: sai khóa riêng hoặc bản mã bị sửa.\n" + ex,
                    "Giải mã thất bại", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_RSA().setVisible(true));
    }
}
