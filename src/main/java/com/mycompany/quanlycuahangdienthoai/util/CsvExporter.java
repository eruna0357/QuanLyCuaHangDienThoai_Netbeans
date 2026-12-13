package com.mycompany.quanlycuahangdienthoai.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import javax.swing.table.TableModel;

/**
 * Tiện ích xuất dữ liệu từ {@link TableModel} ra tệp CSV chuẩn UTF-8 (có BOM)
 * để mở trực tiếp bằng Microsoft Excel không bị lỗi font tiếng Việt.
 */
public final class CsvExporter {

    private CsvExporter() {
    }

    public static void exportTableToCsv(TableModel model, File destination) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(destination);
             OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(osw)) {
            // Ghi UTF-8 BOM để Excel nhận diện đúng tiếng Việt có dấu
            bw.write('\uFEFF');

            int colCount = model.getColumnCount();
            for (int c = 0; c < colCount; c++) {
                bw.write(escapeCsv(model.getColumnName(c)));
                if (c < colCount - 1) {
                    bw.write(',');
                }
            }
            bw.newLine();

            int rowCount = model.getRowCount();
            for (int r = 0; r < rowCount; r++) {
                for (int c = 0; c < colCount; c++) {
                    Object val = model.getValueAt(r, c);
                    bw.write(escapeCsv(val == null ? "" : val.toString()));
                    if (c < colCount - 1) {
                        bw.write(',');
                    }
                }
                bw.newLine();
            }
        }
    }

    private static String escapeCsv(String value) {
        boolean mustQuote = value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r");
        String escaped = value.replace("\"", "\"\"");
        return mustQuote ? "\"" + escaped + "\"" : escaped;
    }
}
