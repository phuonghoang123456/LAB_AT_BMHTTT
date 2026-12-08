package week_04;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.security.KeyPair;
import java.security.PublicKey;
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
 * Bài 4.1 - Form Bob: trao đổi khóa Diffie-Hellman.
 * Sao chép từ frm_Alice rồi sửa theo hướng dẫn Lab 4 mục B: Bob đọc A.pub để dùng
 * cùng p, g với Alice, lưu B.pub và B.txt.
 * Giao diện viết bằng code Java thuần (không dùng NetBeans GUI Builder / file .form),
 * giữ đúng tên biến, tiêu đề và text mặc định trong hướng dẫn Lab 4.
 * Khóa riêng của Bob chỉ nằm trong bộ nhớ, không bao giờ ghi ra tệp.
 */
public class frm_Bob extends JFrame {

    private KeyPair myKeys;       // cặp khóa DH của Bob (khóa riêng chỉ nằm trong bộ nhớ)
    private PublicKey peerKey;    // khóa công khai của Alice
    private byte[] secret;        // bí mật chung

    private JButton btn_generate;
    private JButton btn_display;
    private JButton btn_secret;
    private JButton btn_encryptkey;
    private JTextArea txt_mykey;
    private JTextArea txt_peerkey;
    private JTextArea txt_secret;
    private JTextField txt_fingerprint;
    private JTextField txt_deskey;
    private JLabel lbl_status;

    public frm_Bob() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Bob - Diffie-Hellman");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        JLabel lbl_title = new JLabel("BOB - TRAO ĐỔI KHÓA DIFFIE-HELLMAN");
        lbl_title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        btn_generate = new JButton("Bob's Key Generate");
        btn_generate.addActionListener(e -> btn_generateActionPerformed(e));
        JLabel lbl_note_generate = new JLabel("→ lưu data_lab4\\B.pub");
        JLabel lbl_mykey = new JLabel("Bob public key:");
        txt_mykey = new JTextArea(2, 50);
        txt_mykey.setLineWrap(true);
        txt_mykey.setWrapStyleWord(true);
        txt_mykey.setEditable(false);
        btn_display = new JButton("Alice's Key Display");
        btn_display.addActionListener(e -> btn_displayActionPerformed(e));
        JLabel lbl_note_display = new JLabel("← đọc data_lab4\\A.pub");
        JLabel lbl_peerkey = new JLabel("Alice public key:");
        txt_peerkey = new JTextArea(2, 50);
        txt_peerkey.setLineWrap(true);
        txt_peerkey.setWrapStyleWord(true);
        txt_peerkey.setEditable(false);
        btn_secret = new JButton("Make Secret Key");
        btn_secret.addActionListener(e -> btn_secretActionPerformed(e));
        JLabel lbl_secret = new JLabel("Shared secret:");
        txt_secret = new JTextArea(2, 50);
        txt_secret.setLineWrap(true);
        txt_secret.setWrapStyleWord(true);
        txt_secret.setEditable(false);
        JLabel lbl_fingerprint = new JLabel("Vân tay SHA-256:");
        txt_fingerprint = new JTextField(16);
        txt_fingerprint.setEditable(false);
        JLabel lbl_note_fingerprint = new JLabel("(so sánh với form bên kia: phải giống nhau)");
        btn_encryptkey = new JButton("Encrypt Secret Key");
        btn_encryptkey.addActionListener(e -> btn_encryptkeyActionPerformed(e));
        JLabel lbl_note_encryptkey = new JLabel("→ tạo khóa DES, lưu data_lab4\\B.txt");
        JLabel lbl_deskey = new JLabel("Khóa DES (HEX):");
        txt_deskey = new JTextField(16);
        txt_deskey.setEditable(false);
        lbl_status = new JLabel("Sẵn sàng.");

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 3; p.add(lbl_title, c);
        c.gridy = 1; c.gridwidth = 1; p.add(btn_generate, c);
        c.gridx = 1; c.gridwidth = 2; p.add(lbl_note_generate, c);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 3; p.add(lbl_mykey, c);
        c.gridy = 3;
        JScrollPane sp_mykey = new JScrollPane(txt_mykey);
        sp_mykey.setPreferredSize(new java.awt.Dimension(600, 50));
        p.add(sp_mykey, c);
        c.gridy = 4; c.gridwidth = 1; p.add(btn_display, c);
        c.gridx = 1; c.gridwidth = 2; p.add(lbl_note_display, c);
        c.gridx = 0; c.gridy = 5; c.gridwidth = 3; p.add(lbl_peerkey, c);
        c.gridy = 6;
        JScrollPane sp_peerkey = new JScrollPane(txt_peerkey);
        sp_peerkey.setPreferredSize(new java.awt.Dimension(600, 50));
        p.add(sp_peerkey, c);
        c.gridy = 7; c.gridwidth = 1; p.add(btn_secret, c);
        c.gridx = 0; c.gridy = 8; c.gridwidth = 3; p.add(lbl_secret, c);
        c.gridy = 9;
        JScrollPane sp_secret = new JScrollPane(txt_secret);
        sp_secret.setPreferredSize(new java.awt.Dimension(600, 50));
        p.add(sp_secret, c);
        c.gridy = 10; c.gridwidth = 1; p.add(lbl_fingerprint, c);
        c.gridx = 1; p.add(txt_fingerprint, c);
        c.gridx = 2; p.add(lbl_note_fingerprint, c);
        c.gridx = 0; c.gridy = 11; p.add(btn_encryptkey, c);
        c.gridx = 1; c.gridwidth = 2; p.add(lbl_note_encryptkey, c);
        c.gridx = 0; c.gridy = 12; c.gridwidth = 1; p.add(lbl_deskey, c);
        c.gridx = 1; c.gridwidth = 2; p.add(txt_deskey, c);
        c.gridx = 0; c.gridy = 13; c.gridwidth = 3; p.add(lbl_status, c);
        getContentPane().add(p);
        pack();
    }

    private void btn_generateActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            PublicKey aliceKey = LocalExchange.loadPublicKey("A.pub");
            myKeys = CryptoUtil.generateDhKeyPair(aliceKey);       // Bob dùng CÙNG p, g của Alice
            LocalExchange.savePublicKey("B.pub", myKeys.getPublic());
            txt_mykey.setText(CryptoUtil.toBase64(myKeys.getPublic().getEncoded()));
            txt_mykey.setCaretPosition(0);
            secret = null;
            txt_secret.setText("");
            txt_fingerprint.setText("");
            txt_deskey.setText("");
            lbl_status.setText("<html>Đã tạo khóa Bob, lưu " + LocalExchange.path("B.pub") + " "
                    + HistoryDao.tryInsert("Bob", "GENERATE_KEY", "SUCCESS") + "</html>");
        } catch (Exception ex) {
            HistoryDao.tryInsert("Bob", "GENERATE_KEY", "FAIL");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_displayActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            peerKey = LocalExchange.loadPublicKey("A.pub");
            txt_peerkey.setText(CryptoUtil.toBase64(peerKey.getEncoded()));
            txt_peerkey.setCaretPosition(0);
            lbl_status.setText("Đã đọc khóa công khai của Alice. " + HistoryDao.tryInsert("Bob",
                    "READ_A.PUB", "SUCCESS"));
        } catch (Exception ex) {
            HistoryDao.tryInsert("Bob", "READ_A.PUB", "FAIL");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_secretActionPerformed(java.awt.event.ActionEvent evt) {
        if (myKeys == null || peerKey == null) {
            JOptionPane.showMessageDialog(this, "Cần bấm Bob's Key Generate và Alice's Key Display trước.");
            return;
        }
        try {
            secret = CryptoUtil.sharedSecret(myKeys.getPrivate(), peerKey);
            txt_secret.setText(CryptoUtil.toHex(secret));
            txt_secret.setCaretPosition(0);
            txt_fingerprint.setText(CryptoUtil.fingerprint(secret));
            lbl_status.setText("Bí mật chung " + secret.length + " byte. " + HistoryDao.tryInsert("Bob",
                    "MAKE_SECRET", "SUCCESS"));
        } catch (Exception ex) {
            HistoryDao.tryInsert("Bob", "MAKE_SECRET", "FAIL");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_encryptkeyActionPerformed(java.awt.event.ActionEvent evt) {
        if (secret == null) {
            JOptionPane.showMessageDialog(this, "Hãy bấm Make Secret Key trước.");
            return;
        }
        try {
            String desKey = CryptoUtil.toHex(CryptoUtil.deriveDesKey(secret));
            LocalExchange.saveText("B.txt", desKey);
            txt_deskey.setText(desKey);
            lbl_status.setText("<html>Đã lưu khóa DES vào " + LocalExchange.path("B.txt") + " "
                    + HistoryDao.tryInsert("Bob", "SAVE_B.TXT", "SUCCESS") + "</html>");
        } catch (Exception ex) {
            HistoryDao.tryInsert("Bob", "SAVE_B.TXT", "FAIL");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_Bob().setVisible(true));
    }
}
