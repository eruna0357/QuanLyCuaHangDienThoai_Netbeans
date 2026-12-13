package com.mycompany.quanlycuahangdienthoai.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Lớp kiểm tra tính hợp lệ dữ liệu đầu vào và định dạng hiển thị tiền tệ/ngày tháng.
 */
public final class Validator {

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DecimalFormat MONEY_FORMAT;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("vi-VN"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        MONEY_FORMAT = new DecimalFormat("#,##0", symbols);
        MONEY_FORMAT.setRoundingMode(RoundingMode.HALF_UP);
    }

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
        String cleaned = requireNonBlank(raw, fieldLabel)
                .replaceAll("(?i)(vnđ|vnd|đ)", "")
                .replace(" ", "")
                .trim();

        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException(fieldLabel + " không được để trống.");
        }

        BigDecimal val;
        if (cleaned.matches("\\d+")) {
            val = new BigDecimal(cleaned);
        } else if (cleaned.matches("\\d{1,3}(\\.\\d{3})+")) {
            // Định dạng phân cách hàng nghìn bằng dấu chấm (vd: 174.000.000)
            val = new BigDecimal(cleaned.replace(".", ""));
        } else if (cleaned.matches("\\d{1,3}(,\\d{3})+")) {
            // Định dạng phân cách hàng nghìn bằng dấu phẩy (vd: 174,000,000)
            val = new BigDecimal(cleaned.replace(",", ""));
        } else if (cleaned.matches("\\d+\\.\\d{1,2}")) {
            val = new BigDecimal(cleaned).setScale(0, RoundingMode.HALF_UP);
        } else if (cleaned.matches("\\d+,\\d{1,2}")) {
            val = new BigDecimal(cleaned.replace(",", ".")).setScale(0, RoundingMode.HALF_UP);
        } else {
            throw new IllegalArgumentException(
                    fieldLabel + " phải là số tiền hợp lệ (ví dụ: 174000000 hoặc 174.000.000).");
        }

        if (val.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(fieldLabel + " không được âm.");
        }
        return val;
    }

    public static LocalDate requireDate(String raw, String fieldLabel) {
        String text = requireNonBlank(raw, fieldLabel);
        try {
            return LocalDate.parse(text, DATE_FORMATTER);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(fieldLabel + " phải đúng định dạng yyyy-MM-dd (ví dụ: 2026-10-15).");
        }
    }

    public static String formatMoneyNumber(BigDecimal amount) {
        if (amount == null) {
            return "0";
        }
        return MONEY_FORMAT.format(amount.setScale(0, RoundingMode.HALF_UP));
    }

    public static String formatMoney(BigDecimal amount) {
        return formatMoneyNumber(amount) + "đ";
    }
}
