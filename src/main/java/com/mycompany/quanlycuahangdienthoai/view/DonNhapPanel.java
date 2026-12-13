package com.mycompany.quanlycuahangdienthoai.view;

import com.mycompany.quanlycuahangdienthoai.model.DonNhap;
import com.mycompany.quanlycuahangdienthoai.model.SanPham;
import com.mycompany.quanlycuahangdienthoai.service.DonNhapService;
import com.mycompany.quanlycuahangdienthoai.service.SanPhamService;
import com.mycompany.quanlycuahangdienthoai.util.Validator;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Giao diện quản lý Đơn nhập hàng ({@code don_nhap_hang}).
 */
public class DonNhapPanel extends JPanel implements RefreshablePanel {

    private final DonNhapService donNhapService = new DonNhapService();
    private final SanPhamService sanPhamService = new SanPhamService();
    private final Runnable onDataChanged;

    private final JTextField txtMaDonNhap = new JTextField(16);
    private final JComboBox<String> cboSanPham = new JComboBox<>();
    private final JTextField txtSoLuong = new JTextField(10);
    private final JTextField txtThanhTien = new JTextField(16);
    private final JTextField txtNgayNhap = new JTextField(LocalDate.now().format(Validator.DATE_FORMATTER), 14);
    private final JTextField txtTimKiem = new JTextField(22);

    private final DefaultTableModel tableModel = UIHelper.createReadOnlyTableModel(
            new String[]{"Mã đơn nhập", "Mã sản phẩm", "Số lượng", "Thành tiền (VNĐ)", "Ngày nhập hàng"}
    );
    private final JTable table = new JTable(tableModel);

    public DonNhapPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin đơn nhập hàng"));

        UIHelper.addFormRow(formPanel, 0, "Mã đơn nhập (*):", txtMaDonNhap);
        UIHelper.addFormRow(formPanel, 1, "Sản phẩm (*):", cboSanPham);
        UIHelper.addFormRow(formPanel, 2, "Số lượng (*):", txtSoLuong);
        UIHelper.addFormRow(formPanel, 3, "Thành tiền (*):", txtThanhTien);
        UIHelper.addFormRow(formPanel, 4, "Ngày nhập (yyyy-MM-dd) (*):", txtNgayNhap);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnLamMoi = new JButton("Làm mới");
        JButton btnXuatCsv = new JButton("Xuất CSV");
        btnPanel.add(btnThem);
        btnPanel.add(btnSua);
        btnPanel.add(btnXoa);
        btnPanel.add(btnLamMoi);
        btnPanel.add(btnXuatCsv);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        JButton btnTim = new JButton("Tìm kiếm");
        JButton btnHienTatCa = new JButton("Hiện tất cả");
        searchPanel.add(new JLabel("Từ khóa (Mã đơn / Mã SP):"));
        searchPanel.add(txtTimKiem);
        searchPanel.add(btnTim);
        searchPanel.add(btnHienTatCa);

        JPanel actionBar = new JPanel(new BorderLayout());
        actionBar.add(btnPanel, BorderLayout.WEST);
        actionBar.add(searchPanel, BorderLayout.EAST);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(actionBar, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        UIHelper.configureTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.convertRowIndexToModel(table.getSelectedRow());
                txtMaDonNhap.setText(String.valueOf(tableModel.getValueAt(row, 0)));
                UIHelper.selectComboByCode(cboSanPham, String.valueOf(tableModel.getValueAt(row, 1)));
                txtSoLuong.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                txtThanhTien.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                txtNgayNhap.setText(String.valueOf(tableModel.getValueAt(row, 4)));
                txtMaDonNhap.setEditable(false);
            }
        });

        btnThem.addActionListener(e -> handleAdd());
        btnSua.addActionListener(e -> handleUpdate());
        btnXoa.addActionListener(e -> handleDelete());
        btnLamMoi.addActionListener(e -> resetAndReload());
        btnXuatCsv.addActionListener(e -> UIHelper.exportTableWithChooser(this, table, "don_nhap_hang"));
        btnTim.addActionListener(e -> handleSearch());
        txtTimKiem.addActionListener(e -> handleSearch());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            refreshData();
        });
    }

    private DonNhap readForm(boolean checkCode) {
        String maDon = checkCode
                ? Validator.requireCode(txtMaDonNhap.getText(), "Mã đơn nhập")
                : Validator.requireNonBlank(txtMaDonNhap.getText(), "Mã đơn nhập");
        Object spItem = cboSanPham.getSelectedItem();
        if (spItem == null || spItem.toString().isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn sản phẩm.");
        }
        String maSp = UIHelper.extractCode(spItem.toString());
        int soLuong = Validator.requirePositiveInt(txtSoLuong.getText(), "Số lượng");
        BigDecimal thanhTien = Validator.requireNonNegativeMoney(txtThanhTien.getText(), "Thành tiền");
        LocalDate ngayNhap = Validator.requireDate(txtNgayNhap.getText(), "Ngày nhập hàng");
        return new DonNhap(maDon, maSp, soLuong, thanhTien, ngayNhap);
    }

    private void handleAdd() {
        try {
            DonNhap dn = readForm(true);
            donNhapService.taoDonNhap(dn);
            UIHelper.showInfo(this, "Thêm đơn nhập '" + dn.getMaDonNhap() + "' thành công và đã cộng vào kho hàng.");
            resetAndReload();
            notifyChanged();
        } catch (Exception ex) {
            UIHelper.handleException(this, ex, "thêm đơn nhập hàng");
        }
    }

    private void handleUpdate() {
        if (txtMaDonNhap.isEditable() && txtMaDonNhap.getText().trim().isEmpty()) {
            UIHelper.showWarning(this, "Vui lòng chọn một đơn nhập trong bảng để sửa.");
            return;
        }
        try {
            DonNhap dn = readForm(false);
            donNhapService.suaDonNhap(dn);
            UIHelper.showInfo(this, "Cập nhật đơn nhập '" + dn.getMaDonNhap() + "' thành công.");
            resetAndReload();
            notifyChanged();
        } catch (Exception ex) {
            UIHelper.handleException(this, ex, "cập nhật đơn nhập hàng");
        }
    }

    private void handleDelete() {
        String ma = txtMaDonNhap.getText().trim();
        if (ma.isEmpty()) {
            UIHelper.showWarning(this, "Vui lòng chọn đơn nhập cần xóa trong bảng.");
            return;
        }
        if (!UIHelper.confirmDelete(this, "đơn nhập '" + ma + "' (sẽ trừ lại số lượng trong kho)")) {
            return;
        }
        try {
            donNhapService.xoaDonNhap(ma);
            UIHelper.showInfo(this, "Đã xóa đơn nhập '" + ma + "' và cập nhật lại kho hàng.");
            resetAndReload();
            notifyChanged();
        } catch (Exception ex) {
            UIHelper.handleException(this, ex, "xóa đơn nhập hàng");
        }
    }

    private void handleSearch() {
        try {
            fillTable(donNhapService.timKiem(txtTimKiem.getText()));
        } catch (SQLException ex) {
            UIHelper.handleException(this, ex, "tìm kiếm đơn nhập hàng");
        }
    }

    private void resetAndReload() {
        txtMaDonNhap.setText("");
        txtSoLuong.setText("");
        txtThanhTien.setText("");
        txtNgayNhap.setText(LocalDate.now().format(Validator.DATE_FORMATTER));
        txtMaDonNhap.setEditable(true);
        table.clearSelection();
        refreshData();
        txtMaDonNhap.requestFocusInWindow();
    }

    @Override
    public void refreshData() {
        try {
            cboSanPham.removeAllItems();
            for (SanPham sp : sanPhamService.layTatCa()) {
                cboSanPham.addItem(sp.toString());
            }
            fillTable(donNhapService.layTatCa());
        } catch (SQLException ex) {
            UIHelper.handleException(this, ex, "tải danh sách đơn nhập hàng");
        }
    }

    private void fillTable(List<DonNhap> list) {
        tableModel.setRowCount(0);
        for (DonNhap dn : list) {
            tableModel.addRow(new Object[]{
                    dn.getMaDonNhap(),
                    dn.getMaSanPham(),
                    dn.getSoLuong(),
                    dn.getThanhTien() == null ? "0" : dn.getThanhTien().toPlainString(),
                    dn.getNgayNhapHang() == null ? "" : dn.getNgayNhapHang().format(Validator.DATE_FORMATTER)
            });
        }
    }

    private void notifyChanged() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }

    public JTable getTable() {
        return table;
    }
}
