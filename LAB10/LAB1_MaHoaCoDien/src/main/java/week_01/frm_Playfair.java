package week_01;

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
 * Form MẬT MÃ PLAYFAIR.
 * Giao dien viet bang code Java thuan (khong dung NetBeans GUI Builder / file .form),
 * giu dung ten bien, tieu de, text mac dinh va hanh vi cac nut theo PDF LAB1.
 */
public class frm_Playfair extends JFrame {

    private JTextArea txt_plaintext;
    private JTextField txt_key;
    private JTextArea txt_ciphertext;
    private JButton btn_encrypt;
    private JButton btn_decrypt;
    private JButton btn_save;
    private JButton btn_open;
    private JLabel lbl_status;

    private JTextArea txt_matrix;
    private JButton btn_matrix;
    public frm_Playfair() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Playfair Cipher");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        JLabel lbl_title = new JLabel("MẬT MÃ PLAYFAIR");
        lbl_title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        txt_plaintext = new JTextArea(3, 40);
        txt_plaintext.setLineWrap(true);
        txt_plaintext.setWrapStyleWord(true);
        txt_key = new JTextField("KEYWORD");
        txt_ciphertext = new JTextArea(3, 40);
        txt_ciphertext.setLineWrap(true);
        txt_ciphertext.setWrapStyleWord(true);
        btn_encrypt = new JButton("Encrypt");
        btn_encrypt.addActionListener(e -> btn_encryptActionPerformed(e));
        btn_decrypt = new JButton("Decrypt");
        btn_decrypt.addActionListener(e -> btn_decryptActionPerformed(e));
        btn_save = new JButton("Save Ciphertext File");
        btn_save.addActionListener(e -> btn_saveActionPerformed(e));
        btn_open = new JButton("Open Ciphertext File");
        btn_open.addActionListener(e -> btn_openActionPerformed(e));
        lbl_status = new JLabel("Sẵn sàng.");

        txt_matrix = new JTextArea(5, 9);
        txt_matrix.setEditable(false);
        txt_matrix.setFont(new java.awt.Font("Monospaced", java.awt.Font.BOLD, 14));
        btn_matrix = new JButton("Generate Key Matrix");
        btn_matrix.addActionListener(e -> btn_matrixActionPerformed(e));
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; p.add(lbl_title, c);
        c.gridwidth = 1;
        c.gridy = 1; p.add(new JLabel("Plaintext:"), c);
        c.gridx = 1; p.add(new JScrollPane(txt_plaintext), c);
        c.gridx = 0; c.gridy = 2; p.add(new JLabel("Key:"), c);
        c.gridx = 1; p.add(txt_key, c);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2; p.add(new JLabel("Chỉ gồm chữ A-Z, ví dụ KEYWORD"), c);
        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 4; p.add(new JLabel("Key Matrix:"), c);
        c.gridx = 1; p.add(new JScrollPane(txt_matrix), c);

        c.gridx = 0; c.gridy = 5; p.add(new JLabel("Ciphertext:"), c);
        c.gridx = 1; p.add(new JScrollPane(txt_ciphertext), c);
        JPanel buttons = new JPanel();
        buttons.add(btn_encrypt);
        buttons.add(btn_decrypt);
        buttons.add(btn_open);
        buttons.add(btn_save);

        buttons.add(btn_matrix);
        c.gridx = 0; c.gridy = 6; c.gridwidth = 2; p.add(buttons, c);
        c.gridy = 7; p.add(lbl_status, c);
        getContentPane().add(p);
        pack();
        setMinimumSize(new Dimension(640, getHeight()));
    }

    private void btn_encryptActionPerformed(java.awt.event.ActionEvent evt) {
        String plaintext = txt_plaintext.getText();
        if (plaintext.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy nhập Plaintext trước khi mã hóa.");
            return;
        }
        try {
            String key = txt_key.getText().trim();
            txt_ciphertext.setText(PlayfairCipher.encrypt(plaintext, key));
            lbl_status.setText("Đã mã hóa Playfair (bỏ dấu cách, J -> I, chèn X).");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                  "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_decryptActionPerformed(java.awt.event.ActionEvent evt) {
        String ciphertext = txt_ciphertext.getText();
        if (ciphertext.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy nhập Ciphertext trước khi giải mã.");
            return;
        }
        try {
            String key = txt_key.getText().trim();
            txt_plaintext.setText(PlayfairCipher.decrypt(ciphertext, key));
            lbl_status.setText("Đã giải mã Playfair (còn ký tự đệm X).");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                  "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_saveActionPerformed(java.awt.event.ActionEvent evt) {
        String path = FileTextIO.saveText(this, txt_ciphertext, "playfair_ciphertext.txt");
        if (path != null) {
            lbl_status.setText("Đã lưu tệp: " + path);
        }
    }

    private void btn_openActionPerformed(java.awt.event.ActionEvent evt) {
        String path = FileTextIO.openText(this, txt_ciphertext);
        if (path != null) {
            lbl_status.setText("Đã mở tệp: " + path);
        }
    }

    private void btn_matrixActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            txt_matrix.setText(PlayfairCipher.getKeyMatrix(txt_key.getText()));
            txt_matrix.setCaretPosition(0);
            lbl_status.setText("Đã tạo ma trận khóa 5x5 (I và J dùng chung ô).");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                  "Khóa không hợp lệ", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_Playfair().setVisible(true));
    }
}
