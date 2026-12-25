package week_05;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.file.Path;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bài 5.3 - Form kiểm tra tính toàn vẹn tệp bằng SHA-256. Giao diện viết tay bằng GridBagLayout. */
public class frm_FileHash extends JFrame {

    private JTextField txt_path;
    private JButton btn_choose;
    private JButton btn_hash;
    private JButton btn_save;
    private JButton btn_verify;
    private JTextField txt_hash;
    private JLabel lbl_result;
    private JLabel lbl_status;

    public frm_FileHash() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("File Hash - SHA-256");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("KIỂM TRA TÍNH TOÀN VẸN TỆP (SHA-256)");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 4;
        p.add(lblTitle, c);

        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 1;
        p.add(new JLabel("Tệp:"), c);
        txt_path = new JTextField(30);
        c.gridx = 1; c.gridy = 1; c.gridwidth = 3;
        p.add(txt_path, c);

        btn_choose = new JButton("Choose File");
        btn_choose.addActionListener(e -> btn_chooseActionPerformed());
        c.gridx = 0; c.gridy = 2; c.gridwidth = 1;
        p.add(btn_choose, c);
        btn_hash = new JButton("File Hash");
        btn_hash.addActionListener(e -> btn_hashActionPerformed());
        c.gridx = 1; c.gridy = 2;
        p.add(btn_hash, c);
        btn_save = new JButton("Save Hash");
        btn_save.addActionListener(e -> btn_saveActionPerformed());
        c.gridx = 2; c.gridy = 2;
        p.add(btn_save, c);
        btn_verify = new JButton("Verify Hash");
        btn_verify.addActionListener(e -> btn_verifyActionPerformed());
        c.gridx = 3; c.gridy = 2;
        p.add(btn_verify, c);

        c.gridx = 0; c.gridy = 3;
        p.add(new JLabel("SHA-256:"), c);
        txt_hash = new JTextField(40);
        txt_hash.setEditable(false);
        txt_hash.setFont(new Font("Monospaced", Font.PLAIN, 12));
        c.gridx = 1; c.gridy = 3; c.gridwidth = 3;
        p.add(txt_hash, c);

        c.gridx = 0; c.gridy = 4; c.gridwidth = 1;
        p.add(new JLabel("Kết quả:"), c);
        lbl_result = new JLabel("");
        lbl_result.setFont(new Font("Segoe UI", Font.BOLD, 22));
        c.gridx = 1; c.gridy = 4; c.gridwidth = 3;
        p.add(lbl_result, c);

        lbl_status = new JLabel("Bấm Choose File để chọn tệp.");
        c.gridx = 0; c.gridy = 5; c.gridwidth = 4;
        p.add(lbl_status, c);

        add(p);
        pack();
    }

    /** Tệp đang chọn; báo lỗi nếu ô đường dẫn trống. */
    private Path selectedFile() {
        if (txt_path.getText().isBlank()) {
            throw new IllegalStateException("Hãy bấm Choose File để chọn tệp.");
        }
        return Path.of(txt_path.getText().trim());
    }

    private void btn_chooseActionPerformed() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            txt_path.setText(chooser.getSelectedFile().getAbsolutePath());
            txt_hash.setText("");
            lbl_result.setText("");
        }
    }

    private void btn_hashActionPerformed() {
        try {
            Path file = selectedFile();
            String hash = FileHashUtil.sha256(file);
            txt_hash.setText(hash);
            lbl_status.setText("<html>Đã băm tệp " + file.getFileName() + ". "
                    + HistoryDao.tryInsertDigest("SHA-256", "FILE", file.getFileName().toString(), hash) + "</html>");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_saveActionPerformed() {
        try {
            Path side = FileHashUtil.saveHash(selectedFile());
            lbl_status.setText("<html>Đã lưu " + side + "</html>");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_verifyActionPerformed() {
        try {
            boolean ok = FileHashUtil.verify(selectedFile());
            lbl_result.setText(ok ? "MATCH" : "MISMATCH");
            lbl_result.setForeground(ok ? new Color(0, 128, 0) : Color.RED);
            lbl_status.setText(ok ? "Tệp KHÔNG bị thay đổi so với lúc Save Hash."
                    : "Tệp ĐÃ BỊ THAY ĐỔI so với lúc Save Hash!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_FileHash().setVisible(true));
    }
}
