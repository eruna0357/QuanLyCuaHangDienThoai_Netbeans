package com.mycompany.quanlycuahangdienthoai.view;

import com.mycompany.quanlycuahangdienthoai.model.SanPham;
import com.mycompany.quanlycuahangdienthoai.service.SanPhamService;
import com.mycompany.quanlycuahangdienthoai.util.Validator;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Giao diện quản lý Danh sách sản phẩm ({@code danh_sach_san_pham}).
 */
public class SanPhamPanel extends JPanel implements RefreshablePanel {

    private final SanPhamService sanPhamService = new SanPhamService();
    private final Runnable onDataChanged;

    private final JTextField txtMaSanPham = new JTextField(18);
    private final JTextField txtTenSanPham = new JTextField(24);
    private final JTextField txtDonGia = new JTextField(18);
    private final JTextField txtTimKiem = new JTextField(22);

    private final DefaultTableModel tableModel = UIHelper.createReadOnlyTableModel(
            new String[]{"Mã sản phẩm", "Tên sản phẩm", "Đơn giá (VNĐ)"}
    );
    private final JTable table = new JTable(tableModel);

    public SanPhamPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form nhập liệu
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin sản phẩm"));
        UIHelper.addFormRow(formPanel, 0, "Mã sản phẩm (*):", txtMaSanPham);
        UIHelper.addFormRow(formPanel, 1, "Tên sản phẩm (*):", txtTenSanPham);
        UIHelper.addFormRow(formPanel, 2, "Đơn giá (*):", txtDonGia);

        // Thanh nút chức năng CRUD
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

        // Thanh tìm kiếm
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        JButton btnTim = new JButton("Tìm kiếm");
        JButton btnHienTatCa = new JButton("Hiện tất cả");
        searchPanel.add(new JLabel("Từ khóa (Mã / Tên):"));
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

        // Bảng dữ liệu
        UIHelper.configureTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Sự kiện chọn dòng trên bảng
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.convertRowIndexToModel(table.getSelectedRow());
                txtMaSanPham.setText(String.valueOf(tableModel.getValueAt(row, 0)));
                txtTenSanPham.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                String rawGia = String.valueOf(tableModel.getValueAt(row, 2)).replaceAll("[^0-9.]", "");
                txtDonGia.setText(rawGia);
                txtMaSanPham.setEditable(false);
            }
        });

        btnThem.addActionListener(e -> handleAdd());
        btnSua.addActionListener(e -> handleUpdate());
        btnXoa.addActionListener(e -> handleDelete());
        btnLamMoi.addActionListener(e -> resetAndReload());
        btnXuatCsv.addActionListener(e -> UIHelper.exportTableWithChooser(this, table, "danh_sach_san_pham"));
        btnTim.addActionListener(e -> handleSearch());
        txtTimKiem.addActionListener(e -> handleSearch());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            refreshData();
        });
    }

    private SanPham readForm(boolean checkCode) {
        String ma = checkCode
                ? Validator.requireCode(txtMaSanPham.getText(), "Mã sản phẩm")
                : Validator.requireNonBlank(txtMaSanPham.getText(), "Mã sản phẩm");
        String ten = Validator.requireNonBlank(txtTenSanPham.getText(), "Tên sản phẩm");
        BigDecimal donGia = Validator.requireNonNegativeMoney(txtDonGia.getText(), "Đơn giá");
        return new SanPham(ma, ten, donGia);
    }

    private void handleAdd() {
        try {
            SanPham sp = readForm(true);
            sanPhamService.themSanPham(sp, 0);
            UIHelper.showInfo(this, "Thêm sản phẩm '" + sp.getMaSanPham() + "' thành công (đã tạo dòng tồn kho ban đầu = 0).");
            resetAndReload();
            notifyChanged();
        } catch (Exception ex) {
            UIHelper.handleException(this, ex, "thêm sản phẩm");
        }
    }

    private void handleUpdate() {
        if (txtMaSanPham.isEditable() && txtMaSanPham.getText().trim().isEmpty()) {
            UIHelper.showWarning(this, "Vui lòng chọn một sản phẩm trong bảng để sửa.");
            return;
        }
        try {
            SanPham sp = readForm(false);
            sanPhamService.suaSanPham(sp);
            UIHelper.showInfo(this, "Cập nhật sản phẩm '" + sp.getMaSanPham() + "' thành công.");
            resetAndReload();
            notifyChanged();
        } catch (Exception ex) {
            UIHelper.handleException(this, ex, "cập nhật sản phẩm");
        }
    }

    private void handleDelete() {
        String ma = txtMaSanPham.getText().trim();
        if (ma.isEmpty()) {
            UIHelper.showWarning(this, "Vui lòng chọn sản phẩm cần xóa trong bảng.");
            return;
        }
        if (!UIHelper.confirmDelete(this, "sản phẩm '" + ma + "'")) {
            return;
        }
        try {
            sanPhamService.xoaSanPham(ma);
            UIHelper.showInfo(this, "Đã xóa sản phẩm '" + ma + "'.");
            resetAndReload();
            notifyChanged();
        } catch (Exception ex) {
            UIHelper.handleException(this, ex, "xóa sản phẩm");
        }
    }

    private void handleSearch() {
        try {
            fillTable(sanPhamService.timKiem(txtTimKiem.getText()));
        } catch (SQLException ex) {
            UIHelper.handleException(this, ex, "tìm kiếm sản phẩm");
        }
    }

    private void resetAndReload() {
        txtMaSanPham.setText("");
        txtTenSanPham.setText("");
        txtDonGia.setText("");
        txtMaSanPham.setEditable(true);
        table.clearSelection();
        refreshData();
        txtMaSanPham.requestFocusInWindow();
    }

    @Override
    public void refreshData() {
        try {
            fillTable(sanPhamService.layTatCa());
        } catch (SQLException ex) {
            UIHelper.handleException(this, ex, "tải danh sách sản phẩm");
        }
    }

    private void fillTable(List<SanPham> list) {
        tableModel.setRowCount(0);
        for (SanPham sp : list) {
            tableModel.addRow(new Object[]{
                    sp.getMaSanPham(),
                    sp.getTenSanPham(),
                    sp.getDonGia() == null ? "0" : sp.getDonGia().toPlainString()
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
