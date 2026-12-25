package week_05;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bài 5.5 - Form băm mật khẩu bằng BCrypt. Giao diện viết tay bằng GridBagLayout. */
public class frm_BCrypt extends JFrame {

    private JTextField txt_user;
    private JPasswordField txt_password;
    private JButton btn_hash;
    private JButton btn_verify;
    private JTextArea txt_hash;
    private JButton btn_register;
    private JButton btn_login;
    private JLabel lbl_result;
    private JLabel lbl_status;

    public frm_BCrypt() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("BCrypt Password");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("BĂM MẬT KHẨU BẰNG BCRYPT");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 3;
        p.add(lblTitle, c);

        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 1;
        p.add(new JLabel("Username:"), c);
        txt_user = new JTextField("sinhvien01", 20);
        c.gridx = 1; c.gridy = 1; c.gridwidth = 2;
        p.add(txt_user, c);

        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 2;
        p.add(new JLabel("Password:"), c);
        txt_password = new JPasswordField(20);
        c.gridx = 1; c.gridy = 2;
        p.add(txt_password, c);
        c.gridx = 2; c.gridy = 2;
        p.add(new JLabel("(ít nhất 8 ký tự)"), c);

        btn_hash = new JButton("Hash Password");
        btn_hash.addActionListener(e -> btn_hashActionPerformed());
        c.gridx = 0; c.gridy = 3; c.gridwidth = 1;
        p.add(btn_hash, c);
        btn_verify = new JButton("Verify Password");
        btn_verify.addActionListener(e -> btn_verifyActionPerformed());
        c.gridx = 1; c.gridy = 3; c.gridwidth = 2;
        p.add(btn_verify, c);

        c.gridx = 0; c.gridy = 4; c.gridwidth = 1;
        p.add(new JLabel("BCrypt hash:"), c);
        txt_hash = new JTextArea(2, 40);
        txt_hash.setLineWrap(true);
        txt_hash.setEditable(false);
        txt_hash.setFont(new Font("Monospaced", Font.PLAIN, 12));
        c.gridx = 0; c.gridy = 5; c.gridwidth = 3;
        p.add(new JScrollPane(txt_hash), c);

        btn_register = new JButton("Register SQL");
        btn_register.addActionListener(e -> btn_registerActionPerformed());
        c.gridx = 0; c.gridy = 6; c.gridwidth = 1;
        p.add(btn_register, c);
        btn_login = new JButton("Login SQL");
        btn_login.addActionListener(e -> btn_loginActionPerformed());
        c.gridx = 1; c.gridy = 6; c.gridwidth = 2;
        p.add(btn_login, c);

        c.gridx = 0; c.gridy = 7; c.gridwidth = 1;
        p.add(new JLabel("Kết quả:"), c);
        lbl_result = new JLabel("");
        lbl_result.setFont(new Font("Segoe UI", Font.BOLD, 20));
        c.gridx = 1; c.gridy = 7; c.gridwidth = 2;
        p.add(lbl_result, c);

        lbl_status = new JLabel("Nhập mật khẩu rồi bấm Hash Password.");
        c.gridx = 0; c.gridy = 8; c.gridwidth = 3;
        p.add(lbl_status, c);

        add(p);
        pack();
    }

    private void btn_hashActionPerformed() {
        String password = new String(txt_password.getPassword());
        try {
            long start = System.currentTimeMillis();
            String hash = BCryptUtil.hash(password);
            txt_hash.setText(hash);
            lbl_result.setText("");
            lbl_status.setText("Băm mất " + (System.currentTimeMillis() - start)
                    + " ms. Bấm lại: chuỗi khác (salt mới).");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Mật khẩu không hợp lệ", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_verifyActionPerformed() {
        String password = new String(txt_password.getPassword());
        try {
            boolean ok = BCryptUtil.verify(password, txt_hash.getText().trim());
            lbl_result.setText(ok ? "ĐÚNG mật khẩu" : "SAI mật khẩu");
            lbl_result.setForeground(ok ? new Color(0, 128, 0) : Color.RED);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_registerActionPerformed() {
        String password = new String(txt_password.getPassword());
        try {
            UserDao.register(txt_user.getText(), password);
            lbl_result.setText("");
            lbl_status.setText("Đăng ký thành công (SQL Server chỉ lưu chuỗi BCrypt).");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (java.sql.SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi SQL Server: " + ex.getMessage(),
                    "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_loginActionPerformed() {
        String password = new String(txt_password.getPassword());
        try {
            boolean ok = UserDao.login(txt_user.getText(), password);
            lbl_result.setText(ok ? "ĐĂNG NHẬP THÀNH CÔNG" : "SAI USERNAME/MẬT KHẨU");
            lbl_result.setForeground(ok ? new Color(0, 128, 0) : Color.RED);
        } catch (java.sql.SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi SQL Server: " + ex.getMessage(),
                    "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_BCrypt().setVisible(true));
    }
}
