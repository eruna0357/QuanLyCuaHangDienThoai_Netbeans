package com.mycompany.quanlycuahangdienthoai.view;

import com.mycompany.quanlycuahangdienthoai.util.DBConnection;
import com.mycompany.quanlycuahangdienthoai.util.DatabaseInitializer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 * Cửa sổ chính ({@link JFrame}) quản lý Cửa hàng Điện thoại kết nối XAMPP MySQL/MariaDB.
 */
public class MainFrame extends JFrame {

    private final JTabbedPane tabbedPane = new JTabbedPane();
    private final JLabel lblStatus = new JLabel("Đang kiểm tra kết nối XAMPP...");

    private KhachHangPanel khachHangPanel;
    private SanPhamPanel sanPhamPanel;
    private KhoHangPanel khoHangPanel;
    private DonMuaPanel donMuaPanel;
    private DonNhapPanel donNhapPanel;
    private ThongKePanel thongKePanel;

    public MainFrame() {
        super("Quản lý Cửa hàng Điện thoại - JDBC / XAMPP");
        initComponents();
        setSize(1080, 700);
        setMinimumSize(new Dimension(880, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        initializeAndLoad();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setJMenuBar(createMenuBar());

        Runnable refreshAll = this::refreshAllTabs;
        khachHangPanel = new KhachHangPanel(refreshAll);
        sanPhamPanel = new SanPhamPanel(refreshAll);
        khoHangPanel = new KhoHangPanel(refreshAll);
        donMuaPanel = new DonMuaPanel(refreshAll);
        donNhapPanel = new DonNhapPanel(refreshAll);
        thongKePanel = new ThongKePanel();

        tabbedPane.setFont(UIHelper.FONT_BOLD);
        tabbedPane.addTab("Khách hàng", khachHangPanel);
        tabbedPane.addTab("Sản phẩm", sanPhamPanel);
        tabbedPane.addTab("Kho hàng", khoHangPanel);
        tabbedPane.addTab("Đơn mua hàng", donMuaPanel);
        tabbedPane.addTab("Đơn nhập hàng", donNhapPanel);
        tabbedPane.addTab("Thống kê", thongKePanel);

        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedComponent() instanceof RefreshablePanel rp) {
                rp.refreshData();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);

        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        lblStatus.setFont(UIHelper.FONT_LABEL);
        statusBar.add(lblStatus, BorderLayout.WEST);
        add(statusBar, BorderLayout.SOUTH);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu mnuSystem = new JMenu("Hệ thống");
        JMenuItem itemInitDb = new JMenuItem("Kiểm tra & Khởi tạo CSDL trên XAMPP");
        JMenuItem itemConfig = new JMenuItem("Cấu hình kết nối XAMPP...");
        JMenuItem itemExport = new JMenuItem("Xuất tab hiện tại ra CSV...");
        JMenuItem itemExit = new JMenuItem("Thoát");

        itemInitDb.addActionListener(e -> initializeAndLoad());
        itemConfig.addActionListener(e -> showConnectionConfigDialog());
        itemExport.addActionListener(e -> exportCurrentTab());
        itemExit.addActionListener(e -> dispose());

        mnuSystem.add(itemInitDb);
        mnuSystem.add(itemConfig);
        mnuSystem.add(itemExport);
        mnuSystem.addSeparator();
        mnuSystem.add(itemExit);

        JMenu mnuNav = new JMenu("Phân hệ");
        String[] tabNames = {"Khách hàng", "Sản phẩm", "Kho hàng", "Đơn mua hàng", "Đơn nhập hàng", "Thống kê"};
        for (int i = 0; i < tabNames.length; i++) {
            final int idx = i;
            JMenuItem item = new JMenuItem(tabNames[i]);
            item.addActionListener(e -> tabbedPane.setSelectedIndex(idx));
            mnuNav.add(item);
        }

        menuBar.add(mnuSystem);
        menuBar.add(mnuNav);
        return menuBar;
    }

    private void exportCurrentTab() {
        java.awt.Component comp = tabbedPane.getSelectedComponent();
        JTable target = null;
        String fileName = "du_lieu";
        if (comp == khachHangPanel) {
            target = khachHangPanel.getTable();
            fileName = "danh_sach_khach_hang";
        } else if (comp == sanPhamPanel) {
            target = sanPhamPanel.getTable();
            fileName = "danh_sach_san_pham";
        } else if (comp == khoHangPanel) {
            target = khoHangPanel.getTable();
            fileName = "kho_hang";
        } else if (comp == donMuaPanel) {
            target = donMuaPanel.getTable();
            fileName = "don_khach_mua_hang";
        } else if (comp == donNhapPanel) {
            target = donNhapPanel.getTable();
            fileName = "don_nhap_hang";
        } else if (comp == thongKePanel) {
            target = thongKePanel.getTable();
            fileName = "thong_ke_san_pham";
        }
        if (target != null) {
            UIHelper.exportTableWithChooser(this, target, fileName);
        }
    }

    private void initializeAndLoad() {
        try {
            DatabaseInitializer.initializeDatabase();
            lblStatus.setForeground(new Color(0, 128, 0));
            lblStatus.setText("Đã kết nối XAMPP MySQL: "
                    + DBConnection.getHost() + ":" + DBConnection.getPort()
                    + " / CSDL: " + DBConnection.getDatabaseName());
            refreshAllTabs();
        } catch (SQLException ex) {
            lblStatus.setForeground(Color.RED);
            lblStatus.setText("Chưa kết nối được XAMPP MySQL ("
                    + DBConnection.getHost() + ":" + DBConnection.getPort() + ")");
            UIHelper.handleException(this, ex, "khởi tạo và kết nối CSDL");
        }
    }

    private void refreshAllTabs() {
        khachHangPanel.refreshData();
        sanPhamPanel.refreshData();
        khoHangPanel.refreshData();
        donMuaPanel.refreshData();
        donNhapPanel.refreshData();
        thongKePanel.refreshData();
    }

    private void showConnectionConfigDialog() {
        JDialog dialog = new JDialog(this, "Cấu hình kết nối XAMPP MySQL", true);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        JTextField txtHost = new JTextField(DBConnection.getHost(), 20);
        JTextField txtPort = new JTextField(DBConnection.getPort(), 20);
        JTextField txtDb = new JTextField(DBConnection.getDatabaseName(), 20);
        JTextField txtUser = new JTextField(DBConnection.getUser(), 20);
        JPasswordField txtPass = new JPasswordField(DBConnection.getPassword(), 20);

        UIHelper.addFormRow(form, 0, "Host:", txtHost);
        UIHelper.addFormRow(form, 1, "Port:", txtPort);
        UIHelper.addFormRow(form, 2, "Tên Database:", txtDb);
        UIHelper.addFormRow(form, 3, "User:", txtUser);
        UIHelper.addFormRow(form, 4, "Password:", txtPass);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSave = new JButton("Lưu & Kết nối");
        JButton btnCancel = new JButton("Hủy");
        actions.add(btnSave);
        actions.add(btnCancel);

        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            try {
                DBConnection.saveLocalConfig(
                        txtHost.getText(),
                        txtPort.getText(),
                        txtDb.getText(),
                        txtUser.getText(),
                        new String(txtPass.getPassword())
                );
                dialog.dispose();
                initializeAndLoad();
            } catch (Exception ex) {
                UIHelper.handleException(dialog, ex, "lưu cấu hình kết nối");
            }
        });

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(actions, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}
