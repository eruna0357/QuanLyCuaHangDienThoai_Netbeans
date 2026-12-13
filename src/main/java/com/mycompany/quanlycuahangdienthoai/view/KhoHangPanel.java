package com.mycompany.quanlycuahangdienthoai.view;

import com.mycompany.quanlycuahangdienthoai.model.KhoHang;
import com.mycompany.quanlycuahangdienthoai.model.SanPham;
import com.mycompany.quanlycuahangdienthoai.service.KhoHangService;
import com.mycompany.quanlycuahangdienthoai.service.SanPhamService;
import com.mycompany.quanlycuahangdienthoai.util.Validator;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.sql.SQLException;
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
 * Giao diện quản lý Kho hàng ({@code kho_hang}).
 */
public class KhoHangPanel extends JPanel implements RefreshablePanel {

    private final KhoHangService khoHangService = new KhoHangService();
    private final SanPhamService sanPhamService = new SanPhamService();
    private final Runnable onDataChanged;

    private final JComboBox<String> cboSanPham = new JComboBox<>();
    private final JTextField txtTenSanPham = new JTextField(24);
    private final JTextField txtSoLuong = new JTextField(12);
    private final JTextField txtTimKiem = new JTextField(22);

    private final DefaultTableModel tableModel = UIHelper.createReadOnlyTableModel(
            new String[]{"Mã sản phẩm", "Tên sản phẩm", "Số lượng tồn"}
    );
    private final JTable table = new JTable(tableModel);

    public KhoHangPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin tồn kho sản phẩm"));
        UIHelper.addFormRow(formPanel, 0, "Mã sản phẩm (*):", cboSanPham);
        UIHelper.addFormRow(formPanel, 1, "Tên sản phẩm (*):", txtTenSanPham);
        UIHelper.addFormRow(formPanel, 2, "Số lượng (*):", txtSoLuong);

        cboSanPham.addActionListener(e -> syncTenSanPhamFromCombo());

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
        searchPanel.add(new JLabel("Từ khóa (Mã / Tên SP):"));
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
                String ma = String.valueOf(tableModel.getValueAt(row, 0));
                UIHelper.selectComboByCode(cboSanPham, ma);
                txtTenSanPham.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                txtSoLuong.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                cboSanPham.setEnabled(false);
            }
        });

        btnThem.addActionListener(e -> handleAdd());
        btnSua.addActionListener(e -> handleUpdate());
        btnXoa.addActionListener(e -> handleDelete());
        btnLamMoi.addActionListener(e -> resetAndReload());
        btnXuatCsv.addActionListener(e -> UIHelper.exportTableWithChooser(this, table, "kho_hang"));
        btnTim.addActionListener(e -> handleSearch());
        txtTimKiem.addActionListener(e -> handleSearch());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            refreshData();
        });
    }

    private void syncTenSanPhamFromCombo() {
        Object selected = cboSanPham.getSelectedItem();
        if (selected == null) {
            return;
        }
        String text = selected.toString();
        int idx = text.indexOf(" - ");
        if (idx >= 0) {
            txtTenSanPham.setText(text.substring(idx + 3).trim());
        }
    }

    private KhoHang readForm() {
        Object selected = cboSanPham.getSelectedItem();
        if (selected == null || selected.toString().isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn Mã sản phẩm (hãy tạo sản phẩm trước nếu danh sách trống).");
        }
        String ma = UIHelper.extractCode(selected.toString());
        String ten = Validator.requireNonBlank(txtTenSanPham.getText(), "Tên sản phẩm");
        int sl = Validator.requireNonNegativeInt(txtSoLuong.getText(), "Số lượng");
        return new KhoHang(ma, ten, sl);
    }

    private void handleAdd() {
        try {
            KhoHang kho = readForm();
            khoHangService.themKhoHang(kho);
            UIHelper.showInfo(this, "Thêm tồn kho cho '" + kho.getMaSanPham() + "' thành công.");
            resetAndReload();
            notifyChanged();
        } catch (Exception ex) {
            UIHelper.handleException(this, ex, "thêm vào kho hàng");
        }
    }

    private void handleUpdate() {
        if (table.getSelectedRow() < 0 && cboSanPham.isEnabled()) {
            UIHelper.showWarning(this, "Vui lòng chọn một dòng trong bảng kho hàng để cập nhật.");
            return;
        }
        try {
            KhoHang kho = readForm();
            khoHangService.suaKhoHang(kho);
            UIHelper.showInfo(this, "Cập nhật tồn kho cho '" + kho.getMaSanPham() + "' thành công.");
            resetAndReload();
            notifyChanged();
        } catch (Exception ex) {
            UIHelper.handleException(this, ex, "cập nhật kho hàng");
        }
    }

    private void handleDelete() {
        Object selected = cboSanPham.getSelectedItem();
        if (selected == null || table.getSelectedRow() < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn dòng cần xóa trong bảng kho hàng.");
            return;
        }
        String ma = UIHelper.extractCode(selected.toString());
        if (!UIHelper.confirmDelete(this, "bản ghi kho hàng của sản phẩm '" + ma + "'")) {
            return;
        }
        try {
            khoHangService.xoaKhoHang(ma);
            UIHelper.showInfo(this, "Đã xóa bản ghi kho hàng của '" + ma + "'.");
            resetAndReload();
            notifyChanged();
        } catch (Exception ex) {
            UIHelper.handleException(this, ex, "xóa bản ghi kho hàng");
        }
    }

    private void handleSearch() {
        try {
            fillTable(khoHangService.timKiem(txtTimKiem.getText()));
        } catch (SQLException ex) {
            UIHelper.handleException(this, ex, "tìm kiếm kho hàng");
        }
    }

    private void resetAndReload() {
        txtSoLuong.setText("");
        cboSanPham.setEnabled(true);
        table.clearSelection();
        refreshData();
    }

    @Override
    public void refreshData() {
        try {
            cboSanPham.removeAllItems();
            for (SanPham sp : sanPhamService.layTatCa()) {
                cboSanPham.addItem(sp.toString());
            }
            syncTenSanPhamFromCombo();
            fillTable(khoHangService.layTatCa());
        } catch (SQLException ex) {
            UIHelper.handleException(this, ex, "tải dữ liệu kho hàng");
        }
    }

    private void fillTable(List<KhoHang> list) {
        tableModel.setRowCount(0);
        for (KhoHang kho : list) {
            tableModel.addRow(new Object[]{
                    kho.getMaSanPham(),
                    kho.getTenSanPham(),
                    kho.getSoLuong()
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
