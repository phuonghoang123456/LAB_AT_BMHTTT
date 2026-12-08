package week_03;

import java.awt.Color;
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
import javax.swing.SwingUtilities;

/**
 * Bài 3.5 - Chữ ký số ECDSA.
 * Giao diện viết bằng code Java thuần (không dùng NetBeans GUI Builder / file .form),
 * giữ đúng tên biến, tiêu đề và text mặc định trong hướng dẫn.
 */
public class frm_ECC_Signature extends JFrame {

    private final ECCSignature ecdsa = new ECCSignature();

    private JTextArea txt_public;
    private JTextArea txt_private;
    private JButton btn_generate;
    private JButton btn_savekeys;
    private JButton btn_loadkeys;
    private JTextArea txt_message;
    private JTextArea txt_signature;
    private JButton btn_sign;
    private JButton btn_verify;
    private JLabel lbl_result;
    private JLabel lbl_status;

    public frm_ECC_Signature() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("ECDSA Signature");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        JLabel lbl_title = new JLabel("CHỮ KÝ SỐ ECDSA (SHA256withECDSA)");
        lbl_title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        txt_public = new JTextArea(2, 40);
        txt_public.setLineWrap(true);
        txt_public.setWrapStyleWord(true);
        txt_public.setEditable(false);
        txt_private = new JTextArea(2, 40);
        txt_private.setLineWrap(true);
        txt_private.setWrapStyleWord(true);
        txt_private.setEditable(false);
        btn_generate = new JButton("Generate Keys");
        btn_generate.addActionListener(e -> btn_generateActionPerformed(e));
        btn_savekeys = new JButton("Save Keys");
        btn_savekeys.addActionListener(e -> btn_savekeysActionPerformed(e));
        btn_loadkeys = new JButton("Load Keys");
        btn_loadkeys.addActionListener(e -> btn_loadkeysActionPerformed(e));
        txt_message = new JTextArea(2, 40);
        txt_message.setLineWrap(true);
        txt_message.setWrapStyleWord(true);
        txt_signature = new JTextArea(2, 40);
        txt_signature.setLineWrap(true);
        txt_signature.setWrapStyleWord(true);
        btn_sign = new JButton("Sign");
        btn_sign.addActionListener(e -> btn_signActionPerformed(e));
        btn_verify = new JButton("Verify");
        btn_verify.addActionListener(e -> btn_verifyActionPerformed(e));
        lbl_result = new JLabel("");
        lbl_result.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 20));
        lbl_status = new JLabel("Bấm Generate Keys hoặc Load Keys.");

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 3; p.add(lbl_title, c);
        c.gridy = 1; p.add(new JLabel("Public key:"), c);
        c.gridy = 2; p.add(new JScrollPane(txt_public), c);
        c.gridy = 3; p.add(new JLabel("Private key:"), c);
        c.gridy = 4; p.add(new JScrollPane(txt_private), c);
        c.gridy = 5; c.gridwidth = 1; p.add(btn_generate, c);
        c.gridx = 1; p.add(btn_savekeys, c);
        c.gridx = 2; p.add(btn_loadkeys, c);
        c.gridx = 0; c.gridy = 6; c.gridwidth = 3; p.add(new JLabel("Message:"), c);
        c.gridy = 7; p.add(new JScrollPane(txt_message), c);
        c.gridy = 8; p.add(new JLabel("Signature:"), c);
        c.gridy = 9; p.add(new JScrollPane(txt_signature), c);
        c.gridy = 10; c.gridwidth = 1; p.add(btn_sign, c);
        c.gridx = 1; p.add(btn_verify, c);
        c.gridx = 2; p.add(lbl_result, c);
        c.gridx = 0; c.gridy = 11; c.gridwidth = 3; p.add(lbl_status, c);
        getContentPane().add(p);
        pack();
    }

    /** Hiện khóa công khai / khóa riêng (Base64) lên form. */
    private void showKeys() {
        txt_public.setText(ecdsa.getPublicKeyBase64());
        txt_private.setText(ecdsa.getPrivateKeyBase64());
        txt_public.setCaretPosition(0);
        txt_private.setCaretPosition(0);
    }

    private void btn_generateActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            ecdsa.generateKeys();
            showKeys();
            lbl_status.setText("Đã tạo cặp khóa mới. Bản mã/chữ ký cũ sẽ không dùng được với khóa mới.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không tạo được khóa: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_savekeysActionPerformed(java.awt.event.ActionEvent evt) {
        if (txt_public.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa có khóa để lưu.");
            return;
        }
        String content = CryptoSupport.toKeyFile(txt_public.getText(), txt_private.getText());
        String path = FileTextIO.saveString(this, content, "ecdsa_keys.txt");
        if (path != null) {
            lbl_status.setText("Đã lưu khóa vào: " + path + " (giữ bí mật dòng PRIVATE).");
        }
    }

    private void btn_loadkeysActionPerformed(java.awt.event.ActionEvent evt) {
        String content = FileTextIO.openString(this);
        if (content == null) {
            return;
        }
        try {
            String[] keys = CryptoSupport.fromKeyFile(content);
            ecdsa.loadKeys(keys[0], keys[1]);
            txt_public.setText(keys[0]);
            txt_private.setText(keys[1]);
            lbl_status.setText("Đã nạp khóa từ tệp.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Tệp khóa không hợp lệ: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_signActionPerformed(java.awt.event.ActionEvent evt) {
        String message = txt_message.getText();
        try {
            txt_signature.setText(ecdsa.sign(message));
            lbl_result.setText("");
            lbl_status.setText("Đã ký bằng KHÓA RIÊNG. " + HistoryDao.tryInsert("ECDSA", "SIGN", message.length(), true));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ký thất bại: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_verifyActionPerformed(java.awt.event.ActionEvent evt) {
        String message = txt_message.getText();
        try {
            boolean ok = ecdsa.verify(message, txt_signature.getText());
            lbl_result.setText(ok ? "VALID" : "INVALID");
            lbl_result.setForeground(ok ? new Color(0, 128, 0) : Color.RED);
            lbl_status.setText("Đã xác minh bằng KHÓA CÔNG KHAI. " + HistoryDao.tryInsert("ECDSA", "VERIFY", message.length(), ok));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Xác minh thất bại: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_ECC_Signature().setVisible(true));
    }
}
