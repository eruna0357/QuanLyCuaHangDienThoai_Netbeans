package com.mycompany.quanlycuahangdienthoai.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Lớp kiểm tra tính hợp lệ dữ liệu đầu vào và định dạng hiển thị tiền tệ/ngày tháng.
 */
public final class Validator {

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final NumberFormat VND_FORMAT = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));

    private Validator() {
    }

    public static String requireNonBlank(String value, String fieldLabel) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldLabel + " không được để trống.");
        }
        return value.trim();
    }

    public static String requireCode(String value, String fieldLabel) {
        String code = requireNonBlank(value, fieldLabel);
        if (!code.matches("[A-Za-z0-9_-]{2,20}")) {
            throw new IllegalArgumentException(
                    fieldLabel + " chỉ được gồm chữ, số, '-' hoặc '_' (từ 2 đến 20 ký tự).");
        }
        return code.toUpperCase(Locale.ROOT);
    }

    public static String requirePhoneNumber(String value) {
        String phone = requireNonBlank(value, "Số điện thoại");
        if (!phone.matches("0\\d{9,10}")) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ (phải bắt đầu bằng 0 và gồm 10-11 chữ số).");
        }
        return phone;
    }

    public static int requirePositiveInt(String raw, String fieldLabel) {
        String text = requireNonBlank(raw, fieldLabel);
        try {
            int val = Integer.parseInt(text);
            if (val <= 0) {
                throw new IllegalArgumentException(fieldLabel + " phải là số nguyên dương (> 0).");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldLabel + " phải là số nguyên hợp lệ.");
        }
    }

    public static int requireNonNegativeInt(String raw, String fieldLabel) {
        String text = requireNonBlank(raw, fieldLabel);
        try {
            int val = Integer.parseInt(text);
            if (val < 0) {
                throw new IllegalArgumentException(fieldLabel + " không được âm.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldLabel + " phải là số nguyên hợp lệ.");
        }
    }

    public static BigDecimal requireNonNegativeMoney(String raw, String fieldLabel) {
        String text = requireNonBlank(raw, fieldLabel).replace(",", "").replace(".", "").trim();
        // Nếu người dùng nhập số thập phân chuẩn có dấu chấm (vd: 15000000.00), giữ lại cách parse gốc trước
        String normalized = raw.trim().replace(",", "");
        try {
            BigDecimal val = new BigDecimal(normalized);
            if (val.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(fieldLabel + " không được âm.");
            }
            return val;
        } catch (NumberFormatException ex) {
            // Thử trường hợp người dùng nhập dấu chấm phân cách hàng nghìn (vd: 29.990.000)
            try {
                BigDecimal val = new BigDecimal(text);
                if (val.compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException(fieldLabel + " không được âm.");
                }
                return val;
            } catch (NumberFormatException ex2) {
                throw new IllegalArgumentException(fieldLabel + " phải là số tiền hợp lệ.");
            }
        }
    }

    public static LocalDate requireDate(String raw, String fieldLabel) {
        String text = requireNonBlank(raw, fieldLabel);
        try {
            return LocalDate.parse(text, DATE_FORMATTER);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(fieldLabel + " phải đúng định dạng yyyy-MM-dd (ví dụ: 2026-10-15).");
        }
    }

    public static String formatMoney(BigDecimal amount) {
        if (amount == null) {
            return "0";
        }
        return VND_FORMAT.format(amount) + " đ";
    }
}
