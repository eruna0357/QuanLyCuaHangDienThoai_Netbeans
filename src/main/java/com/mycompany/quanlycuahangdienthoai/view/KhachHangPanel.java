package com.mycompany.quanlycuahangdienthoai.view;

import com.mycompany.quanlycuahangdienthoai.model.KhachHang;
import com.mycompany.quanlycuahangdienthoai.service.KhachHangService;
import com.mycompany.quanlycuahangdienthoai.util.Validator;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Giao diện quản lý Danh sách khách hàng ({@code danh_sach_khach_hang}).
 */
public class KhachHangPanel extends JPanel implements RefreshablePanel {

    private final KhachHangService khachHangService = new KhachHangService();
    private final Runnable onDataChanged;

    private final JTextField txtMaKhachHang = new JTextField(16);
    private final JTextField txtTenKhachHang = new JTextField(22);
    private final JTextField txtSoDienThoai = new JTextField(16);
    private final JTextArea txtDiaChi = new JTextArea(2, 24);
    private final JTextField txtMaDonMua = new JTextField(16);
    private final JTextField txtTimKiem = new JTextField(22);

    private final DefaultTableModel tableModel = UIHelper.createReadOnlyTableModel(
            new String[]{"Mã khách hàng", "Tên khách hàng", "Số điện thoại", "Địa chỉ", "Mã đơn mua"}
    );
    private final JTable table = new JTable(tableModel);

    public KhachHangPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin khách hàng"));

        UIHelper.addFormRow(formPanel, 0, "Mã khách hàng (*):", txtMaKhachHang);
        UIHelper.addFormRow(formPanel, 1, "Tên khách hàng (*):", txtTenKhachHang);
        UIHelper.addFormRow(formPanel, 2, "Số điện thoại (*):", txtSoDienThoai);

        // Địa chỉ dùng JTextArea
        txtDiaChi.setLineWrap(true);
        txtDiaChi.setWrapStyleWord(true);
        GridBagConstraints gbcLabel = new GridBagConstraints();
        gbcLabel.gridx = 0;
        gbcLabel.gridy = 3;
        gbcLabel.insets = new Insets(5, 8, 5, 8);
        gbcLabel.anchor = GridBagConstraints.NORTHWEST;
        JLabel lblDiaChi = new JLabel("Địa chỉ (*):");
        lblDiaChi.setFont(UIHelper.FONT_LABEL);
        formPanel.add(lblDiaChi, gbcLabel);

        GridBagConstraints gbcArea = new GridBagConstraints();
        gbcArea.gridx = 1;
        gbcArea.gridy = 3;
        gbcArea.weightx = 1.0;
        gbcArea.fill = GridBagConstraints.HORIZONTAL;
        gbcArea.insets = new Insets(5, 4, 5, 8);
        formPanel.add(new JScrollPane(txtDiaChi), gbcArea);

        UIHelper.addFormRow(formPanel, 4, "Mã đơn mua (tùy chọn):", txtMaDonMua);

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
        searchPanel.add(new JLabel("Từ khóa (Mã / Tên / SĐT / Đơn):"));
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
                txtMaKhachHang.setText(String.valueOf(tableModel.getValueAt(row, 0)));
                txtTenKhachHang.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                txtSoDienThoai.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                txtDiaChi.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                Object don = tableModel.getValueAt(row, 4);
                txtMaDonMua.setText(don == null ? "" : don.toString());
                txtMaKhachHang.setEditable(false);
            }
        });

        btnThem.addActionListener(e -> handleAdd());
        btnSua.addActionListener(e -> handleUpdate());
        btnXoa.addActionListener(e -> handleDelete());
        btnLamMoi.addActionListener(e -> resetAndReload());
        btnXuatCsv.addActionListener(e -> UIHelper.exportTableWithChooser(this, table, "danh_sach_khach_hang"));
        btnTim.addActionListener(e -> handleSearch());
        txtTimKiem.addActionListener(e -> handleSearch());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            refreshData();
        });
    }

    private KhachHang readForm(boolean checkCode) {
        String ma = checkCode
                ? Validator.requireCode(txtMaKhachHang.getText(), "Mã khách hàng")
                : Validator.requireNonBlank(txtMaKhachHang.getText(), "Mã khách hàng");
        String ten = Validator.requireNonBlank(txtTenKhachHang.getText(), "Tên khách hàng");
        String sdt = Validator.requirePhoneNumber(txtSoDienThoai.getText());
        String diaChi = Validator.requireNonBlank(txtDiaChi.getText(), "Địa chỉ");
        String maDon = txtMaDonMua.getText() == null ? "" : txtMaDonMua.getText().trim().toUpperCase();
        return new KhachHang(ma, ten, sdt, diaChi, maDon.isEmpty() ? null : maDon);
    }

    private void handleAdd() {
        try {
            KhachHang kh = readForm(true);
            khachHangService.themKhachHang(kh);
            UIHelper.showInfo(this, "Thêm khách hàng '" + kh.getMaKhachHang() + "' thành công.");
            resetAndReload();
            notifyChanged();
        } catch (Exception ex) {
            UIHelper.handleException(this, ex, "thêm khách hàng");
        }
    }

    private void handleUpdate() {
        if (txtMaKhachHang.isEditable() && txtMaKhachHang.getText().trim().isEmpty()) {
            UIHelper.showWarning(this, "Vui lòng chọn một khách hàng trong bảng để sửa.");
            return;
        }
        try {
            KhachHang kh = readForm(false);
            khachHangService.suaKhachHang(kh);
            UIHelper.showInfo(this, "Cập nhật khách hàng '" + kh.getMaKhachHang() + "' thành công.");
            resetAndReload();
            notifyChanged();
        } catch (Exception ex) {
            UIHelper.handleException(this, ex, "cập nhật khách hàng");
        }
    }

    private void handleDelete() {
        String ma = txtMaKhachHang.getText().trim();
        if (ma.isEmpty()) {
            UIHelper.showWarning(this, "Vui lòng chọn khách hàng cần xóa trong bảng.");
            return;
        }
        if (!UIHelper.confirmDelete(this, "khách hàng '" + ma + "'")) {
            return;
        }
        try {
            khachHangService.xoaKhachHang(ma);
            UIHelper.showInfo(this, "Đã xóa khách hàng '" + ma + "'.");
            resetAndReload();
            notifyChanged();
        } catch (Exception ex) {
            UIHelper.handleException(this, ex, "xóa khách hàng");
        }
    }

    private void handleSearch() {
        try {
            fillTable(khachHangService.timKiem(txtTimKiem.getText()));
        } catch (SQLException ex) {
            UIHelper.handleException(this, ex, "tìm kiếm khách hàng");
        }
    }

    private void resetAndReload() {
        txtMaKhachHang.setText("");
        txtTenKhachHang.setText("");
        txtSoDienThoai.setText("");
        txtDiaChi.setText("");
        txtMaDonMua.setText("");
        txtMaKhachHang.setEditable(true);
        table.clearSelection();
        refreshData();
        txtMaKhachHang.requestFocusInWindow();
    }

    @Override
    public void refreshData() {
        try {
            fillTable(khachHangService.layTatCa());
        } catch (SQLException ex) {
            UIHelper.handleException(this, ex, "tải danh sách khách hàng");
        }
    }

    private void fillTable(List<KhachHang> list) {
        tableModel.setRowCount(0);
        for (KhachHang kh : list) {
            tableModel.addRow(new Object[]{
                    kh.getMaKhachHang(),
                    kh.getTenKhachHang(),
                    kh.getSoDienThoai(),
                    kh.getDiaChi(),
                    kh.getMaDonMua() == null ? "" : kh.getMaDonMua()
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
