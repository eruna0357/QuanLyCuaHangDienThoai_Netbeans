package com.mycompany.quanlycuahangdienthoai.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Lớp quản lý kết nối JDBC tới MySQL / MariaDB (XAMPP) dùng chung cho toàn bộ ứng dụng.
 * <p>
 * Thứ tự ưu tiên đọc cấu hình (giúp contributor pull repo về chạy được ngay với XAMPP mặc định,
 * đồng thời cho phép ghi đè cục bộ mà không ảnh hưởng Git):
 * <ol>
 *     <li>Tệp {@code ./db.local.properties} ở thư mục gốc project (nếu tồn tại, được gitignore)</li>
 *     <li>Tệp {@code ./db.properties} ở thư mục làm việc hiện tại (nếu tồn tại)</li>
 *     <li>Tệp {@code /db.properties} trong classpath ({@code src/main/resources/db.properties})</li>
 *     <li>Giá trị mặc định của XAMPP ({@code localhost:3306}, user {@code root}, password rỗng)</li>
 * </ol>
 */
public final class DBConnection {

    private static final String DEFAULT_HOST = "localhost";
    private static final String DEFAULT_PORT = "3306";
    private static final String DEFAULT_DB_NAME = "quanly_cuahang_dienthoai";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";
    private static final String DEFAULT_PARAMS =
            "useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh"
            + "&allowPublicKeyRetrieval=true&useSSL=false";

    private static final Properties config = new Properties();

    static {
        loadConfig();
    }

    private DBConnection() {
    }

    /**
     * Nạp lại cấu hình kết nối từ file properties.
     */
    public static synchronized void loadConfig() {
        config.clear();
        config.setProperty("db.host", DEFAULT_HOST);
        config.setProperty("db.port", DEFAULT_PORT);
        config.setProperty("db.name", DEFAULT_DB_NAME);
        config.setProperty("db.user", DEFAULT_USER);
        config.setProperty("db.password", DEFAULT_PASSWORD);
        config.setProperty("db.params", DEFAULT_PARAMS);

        // 1. Đọc từ classpath /db.properties
        try (InputStream is = DBConnection.class.getResourceAsStream("/db.properties")) {
            if (is != null) {
                config.load(new InputStreamReader(is, StandardCharsets.UTF_8));
            }
        } catch (IOException ignored) {
            // Dùng mặc định nếu không đọc được resource
        }

        // 2. Ghi đè bởi ./db.properties nếu có
        loadFromFileIfExists(new File("db.properties"));

        // 3. Ghi đè bởi ./db.local.properties nếu có (dành cho cấu hình riêng từng máy contributor)
        loadFromFileIfExists(new File("db.local.properties"));
    }

    private static void loadFromFileIfExists(File file) {
        if (file.exists() && file.isFile()) {
            try (FileInputStream fis = new FileInputStream(file)) {
                config.load(new InputStreamReader(fis, StandardCharsets.UTF_8));
            } catch (IOException ignored) {
                // Giữ cấu hình đã nạp trước đó
            }
        }
    }

    /**
     * Lưu cấu hình cục bộ vào {@code db.local.properties} (được bỏ qua trong .gitignore)
     * và nạp lại ngay để sử dụng.
     */
    public static synchronized void saveLocalConfig(String host, String port, String dbName,
                                                    String user, String password) throws IOException {
        Properties local = new Properties();
        local.setProperty("db.host", host.trim());
        local.setProperty("db.port", port.trim());
        local.setProperty("db.name", dbName.trim());
        local.setProperty("db.user", user.trim());
        local.setProperty("db.password", password == null ? "" : password);
        local.setProperty("db.params", getParams());

        try (OutputStreamWriter writer = new OutputStreamWriter(
                new FileOutputStream("db.local.properties"), StandardCharsets.UTF_8)) {
            local.store(writer, "Cau hinh ket noi XAMPP cuc bo (khong commit len Git)");
        }
        loadConfig();
    }

    public static String getHost() {
        return config.getProperty("db.host", DEFAULT_HOST).trim();
    }

    public static String getPort() {
        return config.getProperty("db.port", DEFAULT_PORT).trim();
    }

    public static String getDatabaseName() {
        return config.getProperty("db.name", DEFAULT_DB_NAME).trim();
    }

    public static String getUser() {
        return config.getProperty("db.user", DEFAULT_USER).trim();
    }

    public static String getPassword() {
        return config.getProperty("db.password", DEFAULT_PASSWORD);
    }

    public static String getParams() {
        return config.getProperty("db.params", DEFAULT_PARAMS).trim();
    }

    public static String getServerUrl() {
        return String.format("jdbc:mysql://%s:%s/?%s", getHost(), getPort(), getParams());
    }

    public static String getDatabaseUrl() {
        return String.format("jdbc:mysql://%s:%s/%s?%s",
                getHost(), getPort(), getDatabaseName(), getParams());
    }

    /**
     * Mở kết nối tới máy chủ MySQL/MariaDB (chưa chọn database cụ thể),
     * dùng để khởi tạo CSDL khi chưa tồn tại.
     */
    public static Connection getServerConnection() throws SQLException {
        return DriverManager.getConnection(getServerUrl(), getUser(), getPassword());
    }

    /**
     * Mở kết nối tới CSDL {@code quanly_cuahang_dienthoai}.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getDatabaseUrl(), getUser(), getPassword());
    }

    /**
     * Kiểm tra kết nối tới máy chủ XAMPP MySQL/MariaDB.
     */
    public static boolean testServerConnection() {
        try (Connection con = getServerConnection()) {
            return con != null && !con.isClosed();
        } catch (SQLException ex) {
            return false;
        }
    }

    /**
     * Chuyển đổi {@link SQLException} sang thông báo tiếng Việt dễ hiểu cho người dùng.
     */
    public static String translateSQLException(SQLException ex, String actionDescription) {
        int code = ex.getErrorCode();
        String sqlState = ex.getSQLState() == null ? "" : ex.getSQLState();
        String msg = ex.getMessage() == null ? "" : ex.getMessage();

        if (sqlState.startsWith("08") || code == 0 && msg.toLowerCase().contains("communications link failure")) {
            return "Không thể kết nối tới MySQL/MariaDB trên XAMPP (" + getHost() + ":" + getPort() + ").\n"
                    + "Vui lòng kiểm tra xem bạn đã Start dịch vụ MySQL trong XAMPP Control Panel chưa.";
        }
        if (code == 1045) {
            return "Sai tài khoản hoặc mật khẩu đăng nhập MySQL (" + getUser() + ").\n"
                    + "Kiểm tra lại cấu hình trong Menu -> Cấu hình kết nối XAMPP hoặc file db.properties.";
        }
        if (code == 1049) {
            return "Cơ sở dữ liệu '" + getDatabaseName() + "' chưa tồn tại.\n"
                    + "Hãy chọn 'Khởi tạo lại CSDL' trong menu Hệ thống.";
        }
        if (code == 1062) {
            return "Dữ liệu bị trùng khóa chính hoặc trường duy nhất (mã đã tồn tại hoặc số điện thoại bị trùng).";
        }
        if (code == 1451) {
            return "Không thể xóa vì bản ghi này đang được sử dụng ở bảng khác (ràng buộc khóa ngoại).";
        }
        if (code == 1452) {
            return "Mã tham chiếu (khóa ngoại) không tồn tại trong bảng cha (ví dụ: Mã sản phẩm hoặc Mã khách hàng chưa tồn tại).";
        }
        if (code == 3819 || code == 4025) {
            return "Giá trị nhập vào không thỏa mãn ràng buộc hợp lệ (CHECK constraint, ví dụ số lượng hoặc đơn giá âm).";
        }
        return "Lỗi khi " + actionDescription + ": " + msg;
    }
}
