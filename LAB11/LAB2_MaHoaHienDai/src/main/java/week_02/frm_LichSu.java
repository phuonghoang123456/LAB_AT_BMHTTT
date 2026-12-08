package week_02;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

/**
 * Form Lịch sử thao tác - bảng dbo.crypto_history (SQL Server).
 * Giao diện viết bằng code Java thuần (không dùng NetBeans GUI Builder / file .form),
 * giữ đúng tên biến, tiêu đề và hành vi theo Bảng 2.5 trong hướng dẫn.
 */
public class frm_LichSu extends JFrame {

    private JTable tbl_history;
    private JButton btn_refresh;
    private JLabel lbl_status;

    public frm_LichSu() {
        initComponents();
        setLocationRelativeTo(null);
        tbl_history.setModel(HistoryDao.emptyModel());
        loadData();
    }

    private void initComponents() {
        setTitle("Lịch sử thao tác (SQL Server)");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        JLabel lbl_title = new JLabel("LỊCH SỬ THAO TÁC - BẢNG DBO.CRYPTO_HISTORY");
        lbl_title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        tbl_history = new JTable();
        btn_refresh = new JButton("Tải lại");
        btn_refresh.addActionListener(e -> btn_refreshActionPerformed(e));
        lbl_status = new JLabel("Đang tải...");

        JPanel top = new JPanel(new BorderLayout());
        top.add(lbl_title, BorderLayout.WEST);
        top.add(btn_refresh, BorderLayout.EAST);
        JScrollPane scroll = new JScrollPane(tbl_history);
        scroll.setPreferredSize(new Dimension(760, 260));
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(lbl_status, BorderLayout.WEST);

        getContentPane().setLayout(new BorderLayout(5, 5));
        getContentPane().add(top, BorderLayout.NORTH);
        getContentPane().add(scroll, BorderLayout.CENTER);
        getContentPane().add(bottom, BorderLayout.SOUTH);
        pack();
    }

    /** Đọc 50 dòng mới nhất từ SQL Server và hiện lên JTable. */
    private void loadData() {
        try {
            tbl_history.setModel(HistoryDao.loadLatest(50));
            lbl_status.setText("Đã tải " + tbl_history.getRowCount() + " dòng mới nhất từ dbo.crypto_history.");
        } catch (java.sql.SQLException ex) {
            lbl_status.setText("Không đọc được lịch sử: " + ex.getMessage());
        }
    }

    private void btn_refreshActionPerformed(java.awt.event.ActionEvent evt) {
        loadData();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_LichSu().setVisible(true));
    }
}
