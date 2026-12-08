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
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Form Kết nối Microsoft SQL Server (mục 3.5 PDF LAB1).
 * Giao diện viết bằng code Java thuần (không dùng NetBeans GUI Builder / file .form).
 * ĐIỀU CHỈNH SO VỚI PDF (giống LAB11): trên VM Linux, SQL Server 2022 chạy sẵn ở
 * 127.0.0.1:1433 (không phải localhost\\SQLEXPRESS:14333) nên ô Port mặc định là 1433.
 * Mật khẩu chỉ nhập trên form lúc chạy, KHÔNG ghi cứng trong code.
 */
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
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        JLabel lbl_title = new JLabel("KẾT NỐI MICROSOFT SQL SERVER");
        lbl_title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        txt_server = new JTextField("127.0.0.1");
        txt_port = new JTextField("1433");
        txt_database = new JTextField("LAB1_MaHoaCoDien");
        txt_user = new JTextField("lab1_user");
        txt_password = new JPasswordField();
        btn_test = new JButton("Test Connection");
        btn_test.addActionListener(e -> btn_testActionPerformed(e));
        btn_history = new JButton("Xem lịch sử");
        btn_history.addActionListener(e -> btn_historyActionPerformed(e));
        lbl_status = new JLabel("Chưa kết nối.");

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; p.add(lbl_title, c);
        c.gridwidth = 1;
        c.gridy = 1; p.add(new JLabel("Server:"), c);
        c.gridx = 1; p.add(txt_server, c);
        c.gridx = 0; c.gridy = 2; p.add(new JLabel("Port:"), c);
        c.gridx = 1; p.add(txt_port, c);
        c.gridx = 0; c.gridy = 3; p.add(new JLabel("Database:"), c);
        c.gridx = 1; p.add(txt_database, c);
        c.gridx = 0; c.gridy = 4; p.add(new JLabel("User:"), c);
        c.gridx = 1; p.add(txt_user, c);
        c.gridx = 0; c.gridy = 5; p.add(new JLabel("Password:"), c);
        c.gridx = 1; p.add(txt_password, c);
        JPanel buttons = new JPanel();
        buttons.add(btn_test);
        buttons.add(btn_history);
        c.gridx = 0; c.gridy = 6; c.gridwidth = 2; p.add(buttons, c);
        c.gridy = 7; p.add(lbl_status, c);
        getContentPane().add(p);
        pack();
        setMinimumSize(new Dimension(520, getHeight()));
    }

    private void btn_testActionPerformed(java.awt.event.ActionEvent evt) {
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

    private void btn_historyActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_LichSu().setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_KetNoiSQL().setVisible(true));
    }
}
