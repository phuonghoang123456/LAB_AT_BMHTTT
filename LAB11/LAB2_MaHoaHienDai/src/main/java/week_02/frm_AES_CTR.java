package week_02;

import java.awt.Dimension;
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
 * Form Bài nâng cao 01 - AES-256 chế độ CTR.
 * Giao diện viết bằng code Java thuần (không dùng NetBeans GUI Builder / file .form),
 * giữ đúng tên biến, tiêu đề, text mặc định và hành vi các nút theo Bảng 2.10 trong hướng dẫn.
 */
public class frm_AES_CTR extends JFrame {

    private JTextArea txt_plaintext;
    private JTextField txt_key;
    private JTextField txt_nonce;
    private JTextArea txt_ciphertext;
    private JButton btn_genkey;
    private JButton btn_gennonce;
    private JButton btn_encrypt;
    private JButton btn_decrypt;
    private JButton btn_save;
    private JButton btn_open;
    private JLabel lbl_status;

    public frm_AES_CTR() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("AES-CTR Cipher");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        JLabel lbl_title = new JLabel("BÀI NÂNG CAO 01 - AES-256 CHẾ ĐỘ CTR");
        lbl_title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        txt_plaintext = new JTextArea(3, 40);
        txt_plaintext.setLineWrap(true);
        txt_plaintext.setWrapStyleWord(true);
        txt_key = new JTextField();
        txt_nonce = new JTextField();
        txt_ciphertext = new JTextArea(3, 40);
        txt_ciphertext.setLineWrap(true);
        txt_ciphertext.setWrapStyleWord(true);
        btn_genkey = new JButton("Generate Key");
        btn_genkey.addActionListener(e -> btn_genkeyActionPerformed(e));
        btn_gennonce = new JButton("Generate Nonce");
        btn_gennonce.addActionListener(e -> btn_gennonceActionPerformed(e));
        btn_encrypt = new JButton("Encrypt");
        btn_encrypt.addActionListener(e -> btn_encryptActionPerformed(e));
        btn_decrypt = new JButton("Decrypt");
        btn_decrypt.addActionListener(e -> btn_decryptActionPerformed(e));
        btn_save = new JButton("Save File");
        btn_save.addActionListener(e -> btn_saveActionPerformed(e));
        btn_open = new JButton("Open File");
        btn_open.addActionListener(e -> btn_openActionPerformed(e));
        lbl_status = new JLabel("Sẵn sàng.");

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; p.add(lbl_title, c);
        c.gridwidth = 1;
        c.gridy = 1; p.add(new JLabel("Plaintext:"), c);
        c.gridx = 1; p.add(new JScrollPane(txt_plaintext), c);
        c.gridx = 0; c.gridy = 2; p.add(new JLabel("Key (Base64):"), c);
        c.gridx = 1; p.add(txt_key, c);
        c.gridx = 0; c.gridy = 3; p.add(new JLabel(""), c);
        c.gridx = 1; p.add(btn_genkey, c);
        c.gridx = 0; c.gridy = 4; p.add(new JLabel("Nonce (Base64):"), c);
        c.gridx = 1; p.add(txt_nonce, c);
        c.gridx = 0; c.gridy = 5; p.add(new JLabel(""), c);
        c.gridx = 1; p.add(btn_gennonce, c);
        c.gridx = 0; c.gridy = 6; p.add(new JLabel("Ciphertext:"), c);
        c.gridx = 1; p.add(new JScrollPane(txt_ciphertext), c);
        JPanel buttons = new JPanel();
        buttons.add(btn_encrypt);
        buttons.add(btn_decrypt);
        buttons.add(btn_save);
        buttons.add(btn_open);
        c.gridx = 0; c.gridy = 7; c.gridwidth = 2; p.add(buttons, c);
        c.gridy = 8; p.add(lbl_status, c);
        getContentPane().add(p);
        pack();
        setMinimumSize(new Dimension(620, getHeight()));
    }

    private void btn_genkeyActionPerformed(java.awt.event.ActionEvent evt) {
        txt_key.setText(AESCTRCipher.newKey());
        lbl_status.setText("Đã tạo khóa ngẫu nhiên 256 bit.");
    }

    private void btn_gennonceActionPerformed(java.awt.event.ActionEvent evt) {
        txt_nonce.setText(AESCTRCipher.newNonce());
        lbl_status.setText("Đã tạo nonce ngẫu nhiên 96 bit. Mỗi lần mã hóa nên tạo nonce mới.");
    }

    private void btn_encryptActionPerformed(java.awt.event.ActionEvent evt) {
        String plaintext = txt_plaintext.getText();
        if (plaintext.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy nhập Plaintext trước khi mã hóa.");
            return;
        }
        try {
            String ciphertext = AESCTRCipher.encrypt(plaintext, txt_key.getText(), txt_nonce.getText());
            txt_ciphertext.setText(ciphertext);
            lbl_status.setText("<html>Đã mã hóa AES-CTR. " + HistoryDao.tryInsert("AES-CTR", "ENCRYPT", null,
                    plaintext.length(), ciphertext.length()) + "</html>");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Mã hóa thất bại:\n" + ex.getMessage(),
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
            String plaintext = AESCTRCipher.decrypt(ciphertext, txt_key.getText(), txt_nonce.getText());
            txt_plaintext.setText(plaintext);
            lbl_status.setText("<html>Đã giải mã AES-CTR. " + HistoryDao.tryInsert("AES-CTR", "DECRYPT", null,
                    ciphertext.length(), plaintext.length()) + "</html>");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Giải mã thất bại: sai Key hoặc bản mã bị sửa.\n" + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_saveActionPerformed(java.awt.event.ActionEvent evt) {
        if (txt_ciphertext.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Chưa có bản mã để lưu.");
            return;
        }
        String content = AESCTRCipher.toFile(txt_nonce.getText(), txt_ciphertext.getText());
        String path = FileTextIO.saveString(this, content, "aes_ctr_ciphertext.txt");
        if (path != null) {
            lbl_status.setText("Đã lưu nonce + bản mã (không lưu Key) vào: " + path);
        }
    }

    private void btn_openActionPerformed(java.awt.event.ActionEvent evt) {
        String content = FileTextIO.openString(this);
        if (content == null) {
            return;
        }
        try {
            String[] parts = AESCTRCipher.fromFile(content);
            txt_nonce.setText(parts[0]);
            txt_ciphertext.setText(parts[1]);
            lbl_status.setText("Đã mở tệp. Nhập đúng Key rồi bấm Decrypt.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Tệp không hợp lệ", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_AES_CTR().setVisible(true));
    }
}
