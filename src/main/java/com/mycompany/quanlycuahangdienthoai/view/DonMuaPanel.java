package com.mycompany.quanlycuahangdienthoai.view;

import com.mycompany.quanlycuahangdienthoai.model.DonMua;
import com.mycompany.quanlycuahangdienthoai.model.KhachHang;
import com.mycompany.quanlycuahangdienthoai.model.SanPham;
import com.mycompany.quanlycuahangdienthoai.service.DonMuaService;
import com.mycompany.quanlycuahangdienthoai.service.KhachHangService;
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
 * Giao diện quản lý Đơn khách mua hàng ({@code don_khach_mua_hang}).
 */
public class DonMuaPanel extends JPanel implements RefreshablePanel {

    private static final String KHACH_LE_ITEM = "(Không chọn - Khách lẻ)";

    private final DonMuaService donMuaService = new DonMuaService();
    private final SanPhamService sanPhamService = new SanPhamService();
    private final KhachHangService khachHangService = new KhachHangService();
    private final Runnable onDataChanged;

    private final JTextField txtMaDonMua = new JTextField(16);
    private final JComboBox<String> cboKhachHang = new JComboBox<>();
    private final JComboBox<String> cboSanPham = new JComboBox<>();
    private final JTextField txtSoLuong = new JTextField(10);
    private final JTextField txtThanhTien = new JTextField(16);
    private final JTextField txtNgayMua = new JTextField(LocalDate.now().format(Validator.DATE_FORMATTER), 14);
    private final JTextField txtTimKiem = new JTextField(22);

    private final DefaultTableModel tableModel = UIHelper.createReadOnlyTableModel(
            new String[]{"Mã đơn mua", "Mã khách hàng", "Mã sản phẩm", "Số lượng", "Thành tiền (VNĐ)", "Ngày mua hàng"}
    );
    private final JTable table = new JTable(tableModel);

    public DonMuaPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin đơn khách mua hàng"));

        UIHelper.addFormRow(formPanel, 0, "Mã đơn mua (*):", txtMaDonMua);
        UIHelper.addFormRow(formPanel, 1, "Khách hàng:", cboKhachHang);
        UIHelper.addFormRow(formPanel, 2, "Sản phẩm (*):", cboSanPham);
        UIHelper.addFormRow(formPanel, 3, "Số lượng (*):", txtSoLuong);

        // Thành tiền kèm nút Tự tính
        JPanel thanhTienPanel = new JPanel(new BorderLayout(6, 0));
        JButton btnTinhTien = new JButton("Tự tính");
        thanhTienPanel.add(txtThanhTien, BorderLayout.CENTER);
        thanhTienPanel.add(btnTinhTien, BorderLayout.EAST);
        UIHelper.addFormRow(formPanel, 4, "Thành tiền (*):", thanhTienPanel);

        UIHelper.addFormRow(formPanel, 5, "Ngày mua (yyyy-MM-dd) (*):", txtNgayMua);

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
        searchPanel.add(new JLabel("Từ khóa (Mã đơn / KH / SP):"));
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
                txtMaDonMua.setText(String.valueOf(tableModel.getValueAt(row, 0)));
                Object maKhObj = tableModel.getValueAt(row, 1);
                String maKh = maKhObj == null ? "" : maKhObj.toString();
                if (maKh.isBlank()) {
                    cboKhachHang.setSelectedIndex(0);
                } else {
                    UIHelper.selectComboByCode(cboKhachHang, maKh);
                }
                UIHelper.selectComboByCode(cboSanPham, String.valueOf(tableModel.getValueAt(row, 2)));
                txtSoLuong.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                txtThanhTien.setText(String.valueOf(tableModel.getValueAt(row, 4)).replace("đ", "").trim());
                txtNgayMua.setText(String.valueOf(tableModel.getValueAt(row, 5)));
                txtMaDonMua.setEditable(false);
            }
        });

        btnTinhTien.addActionListener(e -> handleTinhTien());
        btnThem.addActionListener(e -> handleAdd());
        btnSua.addActionListener(e -> handleUpdate());
        btnXoa.addActionListener(e -> handleDelete());
        btnLamMoi.addActionListener(e -> resetAndReload());
        btnXuatCsv.addActionListener(e -> UIHelper.exportTableWithChooser(this, table, "don_khach_mua_hang"));
        btnTim.addActionListener(e -> handleSearch());
        txtTimKiem.addActionListener(e -> handleSearch());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            refreshData();
        });
    }

    private void handleTinhTien() {
        try {
            Object spItem = cboSanPham.getSelectedItem();
            if (spItem == null) {
                UIHelper.showWarning(this, "Vui lòng chọn sản phẩm trước.");
                return;
            }
            String maSp = UIHelper.extractCode(spItem.toString());
            int sl = Validator.requirePositiveInt(txtSoLuong.getText(), "Số lượng");
            BigDecimal thanhTien = donMuaService.tinhThanhTien(maSp, sl);
            txtThanhTien.setText(Validator.formatMoneyNumber(thanhTien));
        } catch (Exception ex) {
            UIHelper.handleException(this, ex, "tính thành tiền");
        }
    }

    private DonMua readForm(boolean checkCode) throws SQLException {
        String maDon = checkCode
                ? Validator.requireCode(txtMaDonMua.getText(), "Mã đơn mua")
                : Validator.requireNonBlank(txtMaDonMua.getText(), "Mã đơn mua");

        Object khItem = cboKhachHang.getSelectedItem();
        String maKh = null;
        if (khItem != null && !KHACH_LE_ITEM.equals(khItem.toString())) {
            maKh = UIHelper.extractCode(khItem.toString());
        }

        Object spItem = cboSanPham.getSelectedItem();
        if (spItem == null || spItem.toString().isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn sản phẩm.");
        }
        String maSp = UIHelper.extractCode(spItem.toString());
        int soLuong = Validator.requirePositiveInt(txtSoLuong.getText(), "Số lượng");

        BigDecimal thanhTien;
        if (txtThanhTien.getText().trim().isEmpty()) {
            thanhTien = donMuaService.tinhThanhTien(maSp, soLuong);
            txtThanhTien.setText(Validator.formatMoneyNumber(thanhTien));
        } else {
            thanhTien = Validator.requireNonNegativeMoney(txtThanhTien.getText(), "Thành tiền");
        }

        LocalDate ngayMua = Validator.requireDate(txtNgayMua.getText(), "Ngày mua hàng");
        return new DonMua(maDon, maKh, maSp, soLuong, thanhTien, ngayMua);
    }

    private void handleAdd() {
        try {
            DonMua dm = readForm(true);
            donMuaService.taoDonMua(dm);
            UIHelper.showInfo(this, "Thêm đơn mua '" + dm.getMaDonMua() + "' thành công và đã cập nhật tồn kho.");
            resetAndReload();
            notifyChanged();
        } catch (Exception ex) {
            UIHelper.handleException(this, ex, "thêm đơn mua hàng");
        }
    }

    private void handleUpdate() {
        if (txtMaDonMua.isEditable() && txtMaDonMua.getText().trim().isEmpty()) {
            UIHelper.showWarning(this, "Vui lòng chọn một đơn mua trong bảng để sửa.");
            return;
        }
        try {
            DonMua dm = readForm(false);
            donMuaService.suaDonMua(dm);
            UIHelper.showInfo(this, "Cập nhật đơn mua '" + dm.getMaDonMua() + "' thành công.");
            resetAndReload();
            notifyChanged();
        } catch (Exception ex) {
            UIHelper.handleException(this, ex, "cập nhật đơn mua hàng");
        }
    }

    private void handleDelete() {
        String ma = txtMaDonMua.getText().trim();
        if (ma.isEmpty()) {
            UIHelper.showWarning(this, "Vui lòng chọn đơn mua cần xóa trong bảng.");
            return;
        }
        if (!UIHelper.confirmDelete(this, "đơn mua '" + ma + "' (sẽ hoàn trả số lượng về kho)")) {
            return;
        }
        try {
            donMuaService.xoaDonMua(ma);
            UIHelper.showInfo(this, "Đã xóa đơn mua '" + ma + "' và hoàn trả tồn kho.");
            resetAndReload();
            notifyChanged();
        } catch (Exception ex) {
            UIHelper.handleException(this, ex, "xóa đơn mua hàng");
        }
    }

    private void handleSearch() {
        try {
            fillTable(donMuaService.timKiem(txtTimKiem.getText()));
        } catch (SQLException ex) {
            UIHelper.handleException(this, ex, "tìm kiếm đơn mua hàng");
        }
    }

    private void resetAndReload() {
        txtMaDonMua.setText("");
        txtSoLuong.setText("");
        txtThanhTien.setText("");
        txtNgayMua.setText(LocalDate.now().format(Validator.DATE_FORMATTER));
        txtMaDonMua.setEditable(true);
        table.clearSelection();
        refreshData();
        txtMaDonMua.requestFocusInWindow();
    }

    @Override
    public void refreshData() {
        try {
            cboKhachHang.removeAllItems();
            cboKhachHang.addItem(KHACH_LE_ITEM);
            for (KhachHang kh : khachHangService.layTatCa()) {
                cboKhachHang.addItem(kh.toString());
            }

            cboSanPham.removeAllItems();
            for (SanPham sp : sanPhamService.layTatCa()) {
                cboSanPham.addItem(sp.toString());
            }

            fillTable(donMuaService.layTatCa());
        } catch (SQLException ex) {
            UIHelper.handleException(this, ex, "tải danh sách đơn mua hàng");
        }
    }

    private void fillTable(List<DonMua> list) {
        tableModel.setRowCount(0);
        for (DonMua dm : list) {
            tableModel.addRow(new Object[]{
                    dm.getMaDonMua(),
                    dm.getMaKhachHang() == null ? "" : dm.getMaKhachHang(),
                    dm.getMaSanPham(),
                    dm.getSoLuong(),
                    Validator.formatMoney(dm.getThanhTien()),
                    dm.getNgayMuaHang() == null ? "" : dm.getNgayMuaHang().format(Validator.DATE_FORMATTER)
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
