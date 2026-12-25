package week_05;

import java.awt.Font;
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

/** Bài 5.2 - Form họ hàm băm SHA (SHA-1, SHA-256, SHA-512). Giao diện viết tay bằng GridBagLayout. */
public class frm_SHA extends JFrame {

    private JTextArea txt_plaintext;
    private JButton btn_sha;
    private JTextArea txt_sha1;
    private JTextArea txt_sha256;
    private JTextArea txt_sha512;
    private JLabel lbl_status;

    public frm_SHA() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("SHA Hash");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("HỌ HÀM BĂM SHA (SHA-1, SHA-256, SHA-512)");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        p.add(lblTitle, c);

        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 1;
        p.add(new JLabel("Plaintext:"), c);
        txt_plaintext = new JTextArea(2, 40);
        txt_plaintext.setLineWrap(true);
        c.gridx = 1; c.gridy = 1;
        p.add(new JScrollPane(txt_plaintext), c);

        btn_sha = new JButton("SHA Hash");
        btn_sha.addActionListener(e -> btn_shaActionPerformed());
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        p.add(btn_sha, c);

        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 3;
        p.add(new JLabel("SHA-1:"), c);
        txt_sha1 = new JTextArea(1, 40);
        txt_sha1.setLineWrap(true);
        txt_sha1.setEditable(false);
        txt_sha1.setFont(new Font("Monospaced", Font.PLAIN, 12));
        c.gridx = 1; c.gridy = 3;
        p.add(new JScrollPane(txt_sha1), c);

        c.gridx = 0; c.gridy = 4;
        p.add(new JLabel("SHA-256:"), c);
        txt_sha256 = new JTextArea(1, 40);
        txt_sha256.setLineWrap(true);
        txt_sha256.setEditable(false);
        txt_sha256.setFont(new Font("Monospaced", Font.PLAIN, 12));
        c.gridx = 1; c.gridy = 4;
        p.add(new JScrollPane(txt_sha256), c);

        c.gridx = 0; c.gridy = 5;
        p.add(new JLabel("SHA-512:"), c);
        txt_sha512 = new JTextArea(2, 40);
        txt_sha512.setLineWrap(true);
        txt_sha512.setEditable(false);
        txt_sha512.setFont(new Font("Monospaced", Font.PLAIN, 12));
        c.gridx = 1; c.gridy = 5;
        p.add(new JScrollPane(txt_sha512), c);

        lbl_status = new JLabel("Nhập văn bản rồi bấm SHA Hash.");
        c.gridx = 0; c.gridy = 6; c.gridwidth = 2;
        p.add(lbl_status, c);

        add(p);
        pack();
    }

    private void btn_shaActionPerformed() {
        String text = txt_plaintext.getText();
        try {
            txt_sha1.setText(SHAUtil.sha1(text));
            txt_sha256.setText(SHAUtil.sha256(text));
            txt_sha512.setText(SHAUtil.sha512(text));
            HistoryDao.tryInsertDigest("SHA-1", "TEXT", null, txt_sha1.getText());
            HistoryDao.tryInsertDigest("SHA-512", "TEXT", null, txt_sha512.getText());
            lbl_status.setText("<html>Độ dài: 40 / 64 / 128 ký tự HEX. "
                    + HistoryDao.tryInsertDigest("SHA-256", "TEXT", null, txt_sha256.getText()) + "</html>");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_SHA().setVisible(true));
    }
}
