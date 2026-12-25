package week_05;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Menu chính LAB 5 - Hàm băm, chứng chỉ số, BCrypt. Giao diện viết tay bằng GridBagLayout. */
public class frm_Menu extends JFrame {

    private JButton btn_md5;
    private JButton btn_sha;
    private JButton btn_file;
    private JButton btn_ssl;
    private JButton btn_bcrypt;
    private JButton btn_sql;
    private JButton btn_history;

    public frm_Menu() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("LAB 5 - Hàm băm");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("LAB 5 - HÀM BĂM, CHỨNG CHỈ SỐ, BCRYPT");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        c.gridx = 0; c.gridy = 0;
        p.add(lblTitle, c);

        c.gridx = 0; c.gridy = 1;
        p.add(new JLabel("Chọn bài để mở form tương ứng:"), c);

        btn_md5 = new JButton("5.1 MD5");
        btn_md5.addActionListener(e -> new frm_MD5().setVisible(true));
        c.gridx = 0; c.gridy = 2;
        p.add(btn_md5, c);

        btn_sha = new JButton("5.2 SHA");
        btn_sha.addActionListener(e -> new frm_SHA().setVisible(true));
        c.gridx = 0; c.gridy = 3;
        p.add(btn_sha, c);

        btn_file = new JButton("5.3 File Hash");
        btn_file.addActionListener(e -> new frm_FileHash().setVisible(true));
        c.gridx = 0; c.gridy = 4;
        p.add(btn_file, c);

        btn_ssl = new JButton("5.4 Chứng chỉ X.509");
        btn_ssl.addActionListener(e -> new frm_SSL().setVisible(true));
        c.gridx = 0; c.gridy = 5;
        p.add(btn_ssl, c);

        btn_bcrypt = new JButton("5.5 BCrypt");
        btn_bcrypt.addActionListener(e -> new frm_BCrypt().setVisible(true));
        c.gridx = 0; c.gridy = 6;
        p.add(btn_bcrypt, c);

        btn_sql = new JButton("Kết nối SQL Server");
        btn_sql.addActionListener(e -> new frm_KetNoiSQL().setVisible(true));
        c.gridx = 0; c.gridy = 7;
        p.add(btn_sql, c);

        btn_history = new JButton("Xem lịch sử băm");
        btn_history.addActionListener(e -> new frm_LichSu().setVisible(true));
        c.gridx = 0; c.gridy = 8;
        p.add(btn_history, c);

        add(p);
        pack();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_Menu().setVisible(true));
    }
}
