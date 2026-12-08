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
 * Form Phân tích (tấn công) mật mã cổ điển (Bài nâng cao 02, mục 4 PDF LAB1).
 * Giao diện viết bằng code Java thuần (không dùng NetBeans GUI Builder / file .form).
 */
public class frm_TanCong extends JFrame {

    private JTextArea txt_cipher;
    private JButton btn_bruteforce;
    private JButton btn_frequency;
    private JTextField txt_known_plain;
    private JTextField txt_known_cipher;
    private JButton btn_known;
    private JTextArea txt_result;
    private JLabel lbl_status;

    public frm_TanCong() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Phân tích mật mã cổ điển");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        JLabel lbl_title = new JLabel("PHÂN TÍCH (TẤN CÔNG) MẬT MÃ CỔ ĐIỂN");
        lbl_title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        txt_cipher = new JTextArea(2, 40);
        txt_cipher.setLineWrap(true);
        txt_cipher.setWrapStyleWord(true);
        txt_cipher.setText("KHOOR");
        btn_bruteforce = new JButton("Brute Force Caesar");
        btn_bruteforce.addActionListener(e -> btn_bruteforceActionPerformed(e));
        btn_frequency = new JButton("Frequency Analysis");
        btn_frequency.addActionListener(e -> btn_frequencyActionPerformed(e));
        txt_known_plain = new JTextField("HELLO");
        txt_known_cipher = new JTextField("RIJVS");
        btn_known = new JButton("Known Plaintext (Vigenere)");
        btn_known.addActionListener(e -> btn_knownActionPerformed(e));
        txt_result = new JTextArea(14, 40);
        txt_result.setEditable(false);
        lbl_status = new JLabel("Sẵn sàng.");

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; p.add(lbl_title, c);
        c.gridwidth = 1;
        c.gridy = 1; p.add(new JLabel("Ciphertext:"), c);
        c.gridx = 1; p.add(new JScrollPane(txt_cipher), c);
        JPanel row1 = new JPanel();
        row1.add(btn_bruteforce);
        row1.add(btn_frequency);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2; p.add(row1, c);
        c.gridwidth = 1;
        c.gridy = 3; p.add(new JLabel("Bản rõ đã biết:"), c);
        c.gridx = 1; p.add(txt_known_plain, c);
        c.gridx = 0; c.gridy = 4; p.add(new JLabel("Bản mã:"), c);
        c.gridx = 1; p.add(txt_known_cipher, c);
        c.gridx = 0; c.gridy = 5; c.gridwidth = 2; p.add(btn_known, c);
        c.gridy = 6; p.add(new JLabel("Kết quả:"), c);
        c.gridy = 7; c.fill = GridBagConstraints.BOTH;
        c.weightx = 1.0; c.weighty = 1.0;
        JScrollPane scroll = new JScrollPane(txt_result);
        scroll.setPreferredSize(new Dimension(560, 250));
        p.add(scroll, c);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 0; c.weighty = 0;
        c.gridy = 8; p.add(lbl_status, c);
        getContentPane().add(p);
        pack();
        setMinimumSize(new Dimension(640, getHeight()));
    }

    private void btn_bruteforceActionPerformed(java.awt.event.ActionEvent evt) {
        String cipher = txt_cipher.getText().trim();
        if (cipher.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy nhập Ciphertext.");
            return;
        }
        txt_result.setText(AttackDemos.caesarBruteForce(cipher));
        txt_result.setCaretPosition(0);
        lbl_status.setText("Đã thử đủ 26 khóa Caesar.");
    }

    private void btn_frequencyActionPerformed(java.awt.event.ActionEvent evt) {
        String cipher = txt_cipher.getText().trim();
        if (cipher.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy nhập Ciphertext.");
            return;
        }
        txt_result.setText(AttackDemos.frequency(cipher));
        txt_result.setCaretPosition(0);
        lbl_status.setText("Đã thống kê tần suất chữ cái.");
    }

    private void btn_knownActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            String key = AttackDemos.knownPlaintext(txt_known_plain.getText(), txt_known_cipher.getText());
            txt_result.setText("Khóa Vigenère suy ra từng vị trí: " + key
                  + "\nNếu khóa ngắn hơn bản rõ, khóa sẽ lặp lại (KEY KEY ...).");
            lbl_status.setText("Khóa suy ra: " + key);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                  "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_TanCong().setVisible(true));
    }
}
