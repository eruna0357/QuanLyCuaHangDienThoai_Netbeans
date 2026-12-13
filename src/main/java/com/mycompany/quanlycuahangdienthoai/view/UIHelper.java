package com.mycompany.quanlycuahangdienthoai.view;

import com.mycompany.quanlycuahangdienthoai.util.CsvExporter;
import com.mycompany.quanlycuahangdienthoai.util.DBConnection;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Tiện ích dùng chung cho các màn hình Swing nhằm tránh trùng lặp mã giao diện.
 */
public final class UIHelper {

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    private UIHelper() {
    }

    public static DefaultTableModel createReadOnlyTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void configureTable(JTable table) {
        table.setRowHeight(26);
        table.setFont(FONT_LABEL);
        table.getTableHeader().setFont(FONT_BOLD);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
    }

    public static void addFormRow(JComponent panel, int row, String labelText, JComponent field) {
        GridBagConstraints gbcLabel = new GridBagConstraints();
        gbcLabel.gridx = 0;
        gbcLabel.gridy = row;
        gbcLabel.insets = new Insets(5, 8, 5, 8);
        gbcLabel.anchor = GridBagConstraints.WEST;
        JLabel label = new JLabel(labelText);
        label.setFont(FONT_LABEL);
        panel.add(label, gbcLabel);

        GridBagConstraints gbcField = new GridBagConstraints();
        gbcField.gridx = 1;
        gbcField.gridy = row;
        gbcField.weightx = 1.0;
        gbcField.fill = GridBagConstraints.HORIZONTAL;
        gbcField.insets = new Insets(5, 4, 5, 8);
        panel.add(field, gbcField);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirmDelete(Component parent, String itemDescription) {
        int choice = JOptionPane.showConfirmDialog(
                parent,
                "Bạn có chắc chắn muốn xóa " + itemDescription + " không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        return choice == JOptionPane.YES_OPTION;
    }

    public static void handleException(Component parent, Exception ex, String actionDescription) {
        if (ex instanceof IllegalArgumentException) {
            showWarning(parent, ex.getMessage());
        } else if (ex instanceof SQLException sqlEx) {
            JOptionPane.showMessageDialog(
                    parent,
                    DBConnection.translateSQLException(sqlEx, actionDescription),
                    "Lỗi cơ sở dữ liệu",
                    JOptionPane.ERROR_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    parent,
                    "Không thể " + actionDescription + ": " + ex.getMessage(),
                    "Lỗi hệ thống",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Chọn mục trong {@link JComboBox} có tiền tố trùng với {@code code} (ví dụ: {@code SP01 - ...}).
     */
    public static void selectComboByCode(JComboBox<String> combo, String code) {
        if (code == null || code.isBlank()) {
            if (combo.getItemCount() > 0) {
                combo.setSelectedIndex(0);
            }
            return;
        }
        String target = code.trim();
        for (int i = 0; i < combo.getItemCount(); i++) {
            String item = combo.getItemAt(i);
            if (extractCode(item).equalsIgnoreCase(target)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    public static String extractCode(String comboItem) {
        if (comboItem == null) {
            return "";
        }
        int idx = comboItem.indexOf(" - ");
        return (idx >= 0 ? comboItem.substring(0, idx) : comboItem).trim();
    }

    public static void exportTableWithChooser(Component parent, JTable table, String defaultFileName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Xuất danh sách ra tệp CSV");
        chooser.setSelectedFile(new File(defaultFileName + ".csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV (UTF-8) (*.csv)", "csv"));

        if (chooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getParentFile(), file.getName() + ".csv");
            }
            try {
                CsvExporter.exportTableToCsv(table.getModel(), file);
                showInfo(parent, "Đã xuất dữ liệu thành công ra tệp:\n" + file.getAbsolutePath());
            } catch (IOException ex) {
                showWarning(parent, "Không thể ghi tệp CSV: " + ex.getMessage());
            }
        }
    }
}
