package com.mycompany.quanlycuahangdienthoai.view;

import com.mycompany.quanlycuahangdienthoai.service.ThongKeService;
import com.mycompany.quanlycuahangdienthoai.util.Validator;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Giao diện Thống kê tổng hợp bằng SQL (COUNT, SUM, GROUP BY).
 */
public class ThongKePanel extends JPanel implements RefreshablePanel {

    private final ThongKeService thongKeService = new ThongKeService();

    private final JLabel lblSanPham = createCardLabel();
    private final JLabel lblTonKho = createCardLabel();
    private final JLabel lblKhachHang = createCardLabel();
    private final JLabel lblDoanhThu = createCardLabel();
    private final JLabel lblChiPhiNhap = createCardLabel();

    private final DefaultTableModel tableModel = UIHelper.createReadOnlyTableModel(
            new String[]{"Mã sản phẩm", "Tên sản phẩm", "Tồn kho", "Tổng SL bán", "Doanh thu (VNĐ)", "Tổng SL nhập"}
    );
    private final JTable table = new JTable(tableModel);

    public ThongKePanel() {
        initUI();
    }

    private static JLabel createCardLabel() {
        JLabel label = new JLabel("0", SwingConstants.CENTER);
        label.setFont(UIHelper.FONT_TITLE);
        return label;
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel cardsPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        cardsPanel.add(wrapCard("Tổng sản phẩm", lblSanPham));
        cardsPanel.add(wrapCard("Tổng tồn kho", lblTonKho));
        cardsPanel.add(wrapCard("Tổng khách hàng", lblKhachHang));
        cardsPanel.add(wrapCard("Tổng doanh thu", lblDoanhThu));
        cardsPanel.add(wrapCard("Tổng chi phí nhập", lblChiPhiNhap));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnRefresh = new JButton("Cập nhật thống kê");
        JButton btnExport = new JButton("Xuất báo cáo CSV");
        actionPanel.add(btnRefresh);
        actionPanel.add(btnExport);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(cardsPanel, BorderLayout.CENTER);
        topPanel.add(actionPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        UIHelper.configureTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> refreshData());
        btnExport.addActionListener(e -> UIHelper.exportTableWithChooser(this, table, "thong_ke_san_pham"));
    }

    private JPanel wrapCard(String title, JLabel valueLabel) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(valueLabel, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void refreshData() {
        try {
            ThongKeService.TongQuan tq = thongKeService.layTongQuan();
            lblSanPham.setText(String.valueOf(tq.soSanPham()));
            lblTonKho.setText(String.valueOf(tq.tongTonKho()));
            lblKhachHang.setText(String.valueOf(tq.soKhachHang()));
            lblDoanhThu.setText(Validator.formatMoney(tq.tongDoanhThu()));
            lblChiPhiNhap.setText(Validator.formatMoney(tq.tongChiPhiNhap()));

            List<ThongKeService.ThongKeSanPham> list = thongKeService.thongKeTheoSanPham();
            tableModel.setRowCount(0);
            for (ThongKeService.ThongKeSanPham row : list) {
                tableModel.addRow(new Object[]{
                        row.maSanPham(),
                        row.tenSanPham(),
                        row.tonKho(),
                        row.tongSoLuongBan(),
                        Validator.formatMoney(row.tongDoanhThu()),
                        row.tongSoLuongNhap()
                });
            }
        } catch (SQLException ex) {
            UIHelper.handleException(this, ex, "tải dữ liệu thống kê");
        }
    }

    public JTable getTable() {
        return table;
    }
}
