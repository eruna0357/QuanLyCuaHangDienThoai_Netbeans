package com.mycompany.quanlycuahangdienthoai;

import com.mycompany.quanlycuahangdienthoai.view.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Điểm khởi chạy ứng dụng Quản lý Cửa hàng Điện thoại (Java Swing + JDBC XAMPP).
 */
public class QuanLyCuaHangDienThoai {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Sử dụng Look and Feel mặc định nếu hệ thống không hỗ trợ
            }
            new MainFrame().setVisible(true);
        });
    }
}
