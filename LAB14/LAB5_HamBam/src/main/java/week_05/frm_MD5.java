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
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bài 5.1 - Form băm MD5. Máy này không có NetBeans nên giao diện viết tay bằng GridBagLayout. */
public class frm_MD5 extends JFrame {

    private JTextArea txt_plaintext;
    private JButton btn_md5;
    private JTextField txt_hash;
    private JLabel lbl_status;

    public frm_MD5() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("MD5 Hash");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("HÀM BĂM MD5");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        p.add(lblTitle, c);

        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 1;
        p.add(new JLabel("Plaintext:"), c);
        txt_plaintext = new JTextArea(3, 40);
        txt_plaintext.setLineWrap(true);
        c.gridx = 1; c.gridy = 1;
        p.add(new JScrollPane(txt_plaintext), c);

        btn_md5 = new JButton("MD5 Hash");
        btn_md5.addActionListener(e -> btn_md5ActionPerformed());
        c.gridx = 0; c.gridy = 2;
        p.add(btn_md5, c);
        c.gridx = 1; c.gridy = 2;
        p.add(new JLabel("(kết quả: 128 bit = 32 ký tự HEX)"), c);

        c.gridx = 0; c.gridy = 3;
        p.add(new JLabel("MD5:"), c);
        txt_hash = new JTextField(40);
        txt_hash.setEditable(false);
        txt_hash.setFont(new Font("Monospaced", Font.PLAIN, 12));
        c.gridx = 1; c.gridy = 3;
        p.add(txt_hash, c);

        lbl_status = new JLabel("Nhập văn bản rồi bấm MD5 Hash.");
        c.gridx = 0; c.gridy = 4; c.gridwidth = 2;
        p.add(lbl_status, c);

        add(p);
        pack();
    }

    private void btn_md5ActionPerformed() {
        String text = txt_plaintext.getText();
        try {
            String hash = MD5Util.md5(text);
            txt_hash.setText(hash);
            lbl_status.setText("<html>Độ dài " + hash.length() + " ký tự HEX. "
                    + HistoryDao.tryInsertDigest("MD5", "TEXT", null, hash) + "</html>");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_MD5().setVisible(true));
    }
}
