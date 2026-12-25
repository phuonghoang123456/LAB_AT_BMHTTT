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
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Form kết nối Microsoft SQL Server. Giao diện viết tay bằng GridBagLayout. */
public class frm_KetNoiSQL extends JFrame {

    private JTextField txt_server;
    private JTextField txt_port;
    private JTextField txt_database;
    private JTextField txt_user;
    private JPasswordField txt_password;
    private JButton btn_test;
    private JButton btn_history;
    private JLabel lbl_status;

    public frm_KetNoiSQL() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Kết nối Microsoft SQL Server");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("KẾT NỐI MICROSOFT SQL SERVER");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        p.add(lblTitle, c);

        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 1;
        p.add(new JLabel("Server:"), c);
        txt_server = new JTextField("127.0.0.1", 25);
        c.gridx = 1; c.gridy = 1;
        p.add(txt_server, c);

        c.gridx = 0; c.gridy = 2;
        p.add(new JLabel("Port:"), c);
        txt_port = new JTextField("14333", 10);
        c.gridx = 1; c.gridy = 2;
        p.add(txt_port, c);

        c.gridx = 0; c.gridy = 3;
        p.add(new JLabel("Database:"), c);
        txt_database = new JTextField("LAB5_HamBam", 25);
        c.gridx = 1; c.gridy = 3;
        p.add(txt_database, c);

        c.gridx = 0; c.gridy = 4;
        p.add(new JLabel("User:"), c);
        txt_user = new JTextField("lab5_user", 25);
        c.gridx = 1; c.gridy = 4;
        p.add(txt_user, c);

        c.gridx = 0; c.gridy = 5;
        p.add(new JLabel("Password:"), c);
        txt_password = new JPasswordField(25);
        c.gridx = 1; c.gridy = 5;
        p.add(txt_password, c);

        btn_test = new JButton("Test Connection");
        btn_test.addActionListener(e -> btn_testActionPerformed());
        c.gridx = 0; c.gridy = 6;
        p.add(btn_test, c);
        btn_history = new JButton("Xem lịch sử");
        btn_history.addActionListener(e -> btn_historyActionPerformed());
        c.gridx = 1; c.gridy = 6;
        p.add(btn_history, c);

        lbl_status = new JLabel("Chưa kết nối.");
        c.gridx = 0; c.gridy = 7; c.gridwidth = 2;
        p.add(lbl_status, c);

        add(p);
        pack();
    }

    private void btn_testActionPerformed() {
        try {
            int port = Integer.parseInt(txt_port.getText().trim());
            DbConfig.set(txt_server.getText().trim(), port, txt_database.getText().trim(),
                    txt_user.getText().trim(), txt_password.getPassword());
            lbl_status.setText("<html>" + DbConfig.test() + "</html>");
        } catch (Exception ex) {
            DbConfig.clear();
            lbl_status.setText("<html>Kết nối thất bại: " + ex.getMessage() + "</html>");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Không kết nối được SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_historyActionPerformed() {
        new frm_LichSu().setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_KetNoiSQL().setVisible(true));
    }
}
