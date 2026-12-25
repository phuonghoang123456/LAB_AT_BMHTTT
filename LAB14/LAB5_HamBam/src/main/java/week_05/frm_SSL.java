package week_05;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.security.cert.X509Certificate;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bài 5.4 - Form tạo chứng chỉ X.509 tự ký. Giao diện viết tay bằng GridBagLayout. */
public class frm_SSL extends JFrame {

    private JTextField txt_cn;
    private JTextField txt_o;
    private JTextField txt_ou;
    private JTextField txt_l;
    private JTextField txt_st;
    private JTextField txt_c;
    private JButton btn_generate;
    private JButton btn_save;
    private JTextArea txt_info;
    private JTextArea txt_certificate;
    private JLabel lbl_status;

    private X509Certificate certificate; // chứng chỉ

    public frm_SSL() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("X.509 Certificate");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("CHỨNG CHỈ X.509 TỰ KÝ (RSA 2048 + SHA256withRSA)");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 4;
        p.add(lblTitle, c);

        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 1;
        p.add(new JLabel("CN (tên miền):"), c);
        txt_cn = new JTextField("lab5.local", 15);
        c.gridx = 1; c.gridy = 1;
        p.add(txt_cn, c);
        c.gridx = 2; c.gridy = 1;
        p.add(new JLabel("O (tổ chức):"), c);
        txt_o = new JTextField("Truong Dai hoc", 18);
        c.gridx = 3; c.gridy = 1;
        p.add(txt_o, c);

        c.gridx = 0; c.gridy = 2;
        p.add(new JLabel("OU (đơn vị):"), c);
        txt_ou = new JTextField("Khoa CNTT", 15);
        c.gridx = 1; c.gridy = 2;
        p.add(txt_ou, c);
        c.gridx = 2; c.gridy = 2;
        p.add(new JLabel("L (thành phố):"), c);
        txt_l = new JTextField("Ho Chi Minh", 18);
        c.gridx = 3; c.gridy = 2;
        p.add(txt_l, c);

        c.gridx = 0; c.gridy = 3;
        p.add(new JLabel("ST (tỉnh):"), c);
        txt_st = new JTextField("Ho Chi Minh", 15);
        c.gridx = 1; c.gridy = 3;
        p.add(txt_st, c);
        c.gridx = 2; c.gridy = 3;
        p.add(new JLabel("C (quốc gia):"), c);
        txt_c = new JTextField("VN", 5);
        c.gridx = 3; c.gridy = 3;
        p.add(txt_c, c);

        btn_generate = new JButton("Generate Certificate");
        btn_generate.addActionListener(e -> btn_generateActionPerformed());
        c.gridx = 0; c.gridy = 4; c.gridwidth = 2;
        p.add(btn_generate, c);
        btn_save = new JButton("Save Certificate");
        btn_save.addActionListener(e -> btn_saveActionPerformed());
        c.gridx = 2; c.gridy = 4; c.gridwidth = 2;
        p.add(btn_save, c);

        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 5;
        p.add(new JLabel("Thông tin:"), c);
        txt_info = new JTextArea(6, 45);
        txt_info.setLineWrap(true);
        txt_info.setEditable(false);
        txt_info.setFont(new Font("Monospaced", Font.PLAIN, 12));
        c.gridx = 0; c.gridy = 6; c.gridwidth = 4;
        p.add(new JScrollPane(txt_info), c);

        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 7;
        p.add(new JLabel("PEM:"), c);
        txt_certificate = new JTextArea(8, 45);
        txt_certificate.setEditable(false);
        txt_certificate.setFont(new Font("Monospaced", Font.PLAIN, 12));
        c.gridx = 0; c.gridy = 8; c.gridwidth = 4;
        p.add(new JScrollPane(txt_certificate), c);

        lbl_status = new JLabel("Nhập thông tin rồi bấm Generate Certificate.");
        c.gridx = 0; c.gridy = 9; c.gridwidth = 4;
        p.add(lbl_status, c);

        add(p);
        pack();
    }

    private void btn_generateActionPerformed() {
        try {
            certificate = SSLUtil.generate(txt_cn.getText(), txt_o.getText(), txt_ou.getText(),
                    txt_l.getText(), txt_st.getText(), txt_c.getText());
            txt_info.setText(SSLUtil.describe(certificate));
            txt_info.setCaretPosition(0);
            txt_certificate.setText(SSLUtil.toPem(certificate));
            txt_certificate.setCaretPosition(0);
            lbl_status.setText("<html>Đã tạo chứng chỉ. " + HistoryDao.tryInsertCertificate(certificate) + "</html>");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không tạo được chứng chỉ: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_saveActionPerformed() {
        if (certificate == null) {
            JOptionPane.showMessageDialog(this, "Hãy Generate Certificate trước.");
            return;
        }
        String path = FileTextIO.saveString(this, txt_certificate.getText(), "lab5_certificate.pem.txt");
        if (path != null) {
            lbl_status.setText("<html>Đã lưu chứng chỉ PEM: " + path + "</html>");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_SSL().setVisible(true));
    }
}
