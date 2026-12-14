# Quản lý Cửa hàng Điện thoại (Java Swing + JDBC + XAMPP)

Ứng dụng Java Desktop xây dựng theo chuẩn Project học phần **Công nghệ Java (TH4316)**, kết nối trực tiếp MySQL/MariaDB của **XAMPP** thông qua JDBC, tự động khởi tạo cơ sở dữ liệu ngay trong mã nguồn và cung cấp giao diện `JFrame` quản lý đầy đủ Thêm / Sửa / Xóa / Tìm kiếm / Thống kê / Xuất CSV.

---

## 1. Những gì đã được thêm vào Project

### 1.1. Cấu hình Project & CSDL
- **`pom.xml`**: Khai báo Java 21, `UTF-8`, thêm dependency `com.mysql:mysql-connector-j:8.4.0` và cấu hình `maven-compiler-plugin`, `maven-jar-plugin`.
- **`.gitignore`**: Bỏ qua `target/`, `build/`, `dist/`, `nbproject/private/`, `*.class`, và tệp cấu hình riêng từng máy `db.local.properties`.
- **`src/main/resources/db.properties`**: Lưu cấu hình kết nối XAMPP mặc định dùng chung cho cả nhóm (`localhost:3306`, DB `quanly_cuahang_dienthoai`, user `root`, password rỗng, `UTF-8`).
- **`database/quanlycuahangdienthoai.sql`**: Bản SQL sao lưu đầy đủ lệnh `CREATE DATABASE`, `CREATE TABLE`, ràng buộc PK/FK và 10 bản ghi mẫu/bảng (đồng bộ 100% với mã nguồn Java).

### 1.2. Tầng `util` (Kết nối, khởi tạo CSDL, kiểm tra dữ liệu, xuất tệp)
- **`DBConnection.java`**: Quản lý kết nối JDBC dùng chung (`getServerConnection()`, `getConnection()`), nạp cấu hình theo thứ tự ưu tiên (`db.local.properties` -> `./db.properties` -> `classpath:/db.properties` -> mặc định XAMPP), hỗ trợ lưu cấu hình cục bộ và dịch lỗi `SQLException` sang thông báo tiếng Việt.
- **`DatabaseInitializer.java`**: Chứa toàn bộ câu lệnh SQL tạo database `quanly_cuahang_dienthoai` (`utf8mb4_unicode_ci`), tạo 5 bảng với tên cột **tiếng Việt có dấu**, ràng buộc khóa chính/khóa ngoại/CHECK/UNIQUE và hàm `initializeDatabase()` + `seedSampleData()` nạp 10 bản ghi mẫu tiếng Việt có dấu cho mỗi bảng (nếu bảng chưa có dữ liệu).
- **`Validator.java`**: Kiểm tra dữ liệu đầu vào (trường bắt buộc, định dạng mã, số điện thoại 10–11 số, số nguyên dương/không âm, số tiền `BigDecimal`, ngày `yyyy-MM-dd`) và định dạng tiền tệ VNĐ.
- **`CsvExporter.java`**: Xuất dữ liệu từ `JTable` ra tệp `.csv` chuẩn UTF-8 có BOM để mở trên Excel không lỗi font tiếng Việt.

### 1.3. Tầng `model` (Các lớp thực thể OOP)
- **`SanPham.java`**: Ánh xạ bảng `danh_sach_san_pham` (`maSanPham`, `tenSanPham`, `donGia`).
- **`KhoHang.java`**: Ánh xạ bảng `kho_hang` (`maSanPham`, `tenSanPham`, `soLuong`).
- **`KhachHang.java`**: Ánh xạ bảng `danh_sach_khach_hang` (`maKhachHang`, `tenKhachHang`, `soDienThoai`, `diaChi`, `maDonMua`).
- **`DonMua.java`**: Ánh xạ bảng `don_khach_mua_hang` (`maDonMua`, `maKhachHang`, `maSanPham`, `soLuong`, `thanhTien`, `ngayMuaHang`).
- **`DonNhap.java`**: Ánh xạ bảng `don_nhap_hang` (`maDonNhap`, `maSanPham`, `soLuong`, `thanhTien`, `ngayNhapHang`).

### 1.4. Tầng `dao` (Truy cập CSDL bằng `PreparedStatement` + try-with-resources)
- **`GenericDAO.java`**: Interface DAO dùng chung (`findAll`, `findById`, `search`, `insert`, `update`, `delete`).
- **`SanPhamDAO.java`**, **`KhoHangDAO.java`**, **`KhachHangDAO.java`**, **`DonMuaDAO.java`**, **`DonNhapDAO.java`**: Triển khai đầy đủ CRUD, tìm kiếm `LIKE` và hỗ trợ chạy trong transaction qua `Connection` truyền vào.

### 1.5. Tầng `service` (Nghiệp vụ & giao dịch `commit`/`rollback`)
- **`SanPhamService.java`**: Thêm sản phẩm đồng thời tạo dòng tồn kho ban đầu (= 0); sửa tên sản phẩm tự đồng bộ sang `kho_hang`.
- **`KhoHangService.java`**: Quản lý tồn kho gắn với sản phẩm hợp lệ.
- **`KhachHangService.java`**: Quản lý thông tin khách hàng và xử lý trùng mã / trùng SĐT.
- **`DonMuaService.java`**: Tính thành tiền (`Đơn giá × Số lượng`), kiểm tra tồn kho, thêm/sửa/xóa đơn mua đồng thời trừ/hoàn tồn kho và cập nhật `Mã đơn mua` mới nhất của khách hàng trong một transaction.
- **`DonNhapService.java`**: Thêm/sửa/xóa đơn nhập đồng thời cộng/điều chỉnh tồn kho trong một transaction.
- **`ThongKeService.java`**: Truy vấn tổng hợp SQL (`COUNT`, `SUM`, `GROUP BY`) phục vụ màn hình Thống kê.

### 1.6. Tầng `view` (NetBeans JFrame Form kèm bảng Design `.form`) & Lớp khởi chạy
Mỗi màn hình đều được thiết kế dưới dạng cặp **JFrame Form** (`*.java` + `*.form`) mở và chỉnh sửa trực quan được trong tab **Design** của Apache NetBeans:
- **`MainFrame.java` / `MainFrame.form`**: Cửa sổ `JFrame` chính có `JMenuBar` (Hệ thống, Phân hệ), các nút mở nhanh từng phân hệ và thanh trạng thái kết nối XAMPP.
- **`CauHinhXamppFrame.java` / `CauHinhXamppFrame.form`**: Biểu mẫu cấu hình Host/Port/Database/User/Password XAMPP lưu ra `db.local.properties`.
- **`KhachHangFrame.java` / `KhachHangFrame.form`**: Biểu mẫu quản lý Khách hàng (Thêm / Sửa / Xóa / Tìm kiếm / Làm mới / Xuất CSV).
- **`SanPhamFrame.java` / `SanPhamFrame.form`**: Biểu mẫu quản lý Sản phẩm.
- **`KhoHangFrame.java` / `KhoHangFrame.form`**: Biểu mẫu quản lý Kho hàng.
- **`DonMuaFrame.java` / `DonMuaFrame.form`**: Biểu mẫu quản lý Đơn khách mua hàng (tự tính thành tiền, cập nhật tồn kho).
- **`DonNhapFrame.java` / `DonNhapFrame.form`**: Biểu mẫu quản lý Đơn nhập hàng (cộng/điều chỉnh tồn kho).
- **`ThongKeFrame.java` / `ThongKeFrame.form`**: Biểu mẫu Thống kê doanh thu, chi phí nhập và tồn kho theo sản phẩm.
- **`UIHelper.java`**: Tiện ích dùng chung cho các `JFrame` (`JTable`, hộp thoại tiếng Việt, xuất CSV).
- **`QuanLyCuaHangDienThoai.java`**: Hàm `main` thiết lập System Look & Feel và mở `MainFrame`.

---

## 2. Thiết kế CSDL, Khóa chính & Khóa phụ tối ưu

Tên CSDL: `quanly_cuahang_dienthoai` (`CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci`).  
Tên các trường dữ liệu trong SQL đều dùng **tiếng Việt có dấu** để hiển thị rõ ràng trên phpMyAdmin của XAMPP:

| Bảng | Khóa chính (PK) | Khóa ngoại (FK) & Ràng buộc | Các trường dữ liệu |
|---|---|---|---|
| `danh_sach_san_pham` | `Mã sản phẩm` | `CHECK (Đơn giá >= 0)` | `Mã sản phẩm`, `Tên sản phẩm`, `Đơn giá` |
| `kho_hang` | `Mã sản phẩm` | FK `Mã sản phẩm` → `danh_sach_san_pham(Mã sản phẩm)` (1–1) | `Mã sản phẩm`, `Tên sản phẩm`, `Số lượng` |
| `danh_sach_khach_hang` | `Mã khách hàng` | `UNIQUE (Số điện thoại)` | `Mã khách hàng`, `Tên khách hàng`, `Số điện thoại`, `Địa chỉ`, `Mã đơn mua` |
| `don_khach_mua_hang` | `Mã đơn mua` | FK `Mã khách hàng` → `danh_sach_khach_hang`; FK `Mã sản phẩm` → `danh_sach_san_pham` (1–N) | `Mã đơn mua`, `Mã khách hàng`, `Mã sản phẩm`, `Số lượng`, `Thành tiền`, `Ngày mua hàng` |
| `don_nhap_hang` | `Mã đơn nhập` | FK `Mã sản phẩm` → `danh_sach_san_pham` (1–N) | `Mã đơn nhập`, `Mã sản phẩm`, `Số lượng`, `Thành tiền`, `Ngày nhập hàng` |

---

## 3. Yêu cầu trước khi chạy

1. Cài đặt **JDK 21** (hoặc chỉnh `<maven.compiler.release>` trong `pom.xml` về `17` nếu dùng JDK 17).
2. Cài đặt **XAMPP** (có MySQL/MariaDB và phpMyAdmin).
3. Cài đặt **Apache NetBeans** (khuyến nghị NetBeans 19+) hoặc **Maven**.

---

## 4. Hướng dẫn cách chạy (dành cho mọi contributor khi pull từ GitHub)

### Bước 1: Bật MySQL trên XAMPP
1. Mở **XAMPP Control Panel**.
2. Nhấn **Start** ở dòng **MySQL** (nên bật thêm **Apache** nếu muốn mở `http://localhost/phpmyadmin` để kiểm tra bảng SQL).
3. Đảm bảo MySQL chạy ở cổng mặc định `3306`, tài khoản `root`, mật khẩu trống *(nếu máy bạn cấu hình khác, xem mục 5 bên dưới)*.

### Bước 2: Mở và chạy Project trong NetBeans
1. Pull code từ GitHub về máy.
2. Mở NetBeans → **File → Open Project...** → chọn thư mục `QuanLyCuaHangDienThoai_Netbeans`.
3. Chờ NetBeans tải dependency `mysql-connector-j` từ Maven (cần Internet ở lần đầu tiên).
4. Nhấn chuột phải vào Project → **Clean and Build** (hoặc nhấn `Shift + F11`).
5. Nhấn **Run Project** (`F6`) để chạy lớp `QuanLyCuaHangDienThoai`.

*(Nếu chạy bằng dòng lệnh Maven trong thư mục project)*:
```bash
mvn clean compile exec:java
```

### Bước 3: Kiểm tra dữ liệu đã được tạo trên XAMPP
- Ngay khi ứng dụng mở lên, `DatabaseInitializer.initializeDatabase()` sẽ tự động:
  1. Tạo database `quanly_cuahang_dienthoai` nếu chưa tồn tại.
  2. Tạo đủ 5 bảng với tên cột tiếng Việt có dấu và các khóa chính/khóa ngoại.
  3. Chèn sẵn 10 bản ghi mẫu cho mỗi bảng nếu bảng đang trống.
- Thanh trạng thái dưới cùng cửa sổ sẽ hiện màu xanh: `Đã kết nối XAMPP MySQL: localhost:3306 / CSDL: quanly_cuahang_dienthoai`.
- Bạn có thể mở `http://localhost/phpmyadmin` để xem trực tiếp 5 bảng và tên cột tiếng Việt có dấu.

---

## 5. Nếu contributor dùng cổng MySQL khác (3307) hoặc có mật khẩu

Không sửa code Java để tránh xung đột Git! Chọn 1 trong 2 cách:
1. **Ngay trên giao diện ứng dụng:** Vào menu **Hệ thống → Cấu hình kết nối XAMPP...**, nhập `Host`, `Port`, `Tên Database`, `User`, `Password` rồi nhấn **Lưu & Kết nối**. Ứng dụng tự lưu ra tệp `db.local.properties` (đã có trong `.gitignore`).
2. **Tạo thủ công:** Tạo tệp `db.local.properties` ở thư mục gốc project với nội dung tương tự `src/main/resources/db.properties` và chỉnh lại `db.port` / `db.password`.

---

## 6. Hướng dẫn sử dụng nhanh các chức năng trên giao diện
- **Thêm mới:** Nhấn **Làm mới** để xóa trắng form và mở khóa ô mã → nhập thông tin → nhấn **Thêm**.
- **Sửa:** Nhấp chọn một dòng trên bảng `JTable` để dữ liệu tự điền lên form (ô khóa chính được khóa để tránh sửa nhầm khóa) → chỉnh sửa → nhấn **Sửa**.
- **Xóa:** Chọn một dòng trên bảng → nhấn **Xóa** → xác nhận trong hộp thoại (nếu bản ghi đang được tham chiếu bởi khóa ngoại ở bảng khác, hệ thống sẽ báo lỗi ràng buộc khóa ngoại bằng tiếng Việt).
- **Tìm kiếm:** Nhập từ khóa vào ô tìm kiếm → nhấn **Tìm kiếm** (hoặc phím `Enter`); nhấn **Hiện tất cả** để xem toàn bộ.
- **Tự tính thành tiền (tab Đơn mua hàng):** Chọn sản phẩm, nhập số lượng → nhấn **Tự tính** (hoặc để trống ô Thành tiền rồi nhấn Thêm, hệ thống tự nhân theo `Đơn giá × Số lượng` và tự động trừ tồn kho trong transaction).
- **Xuất CSV:** Nhấn **Xuất CSV** ở từng tab (hoặc menu **Hệ thống → Xuất tab hiện tại ra CSV...**) để lưu bảng ra file `.csv` mở trực tiếp bằng Excel.
