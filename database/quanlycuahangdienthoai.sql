-- ============================================================================
-- Tệp SQL khởi tạo CSDL: Quản lý Cửa hàng Điện thoại (XAMPP MySQL / MariaDB)
-- Lưu ý: Toàn bộ câu lệnh SQL này cũng được nhúng trực tiếp trong lớp
--        com.mycompany.quanlycuahangdienthoai.util.DatabaseInitializer
--        để ứng dụng tự động khởi tạo CSDL và dữ liệu mẫu khi khởi chạy.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS `quanly_cuahang_dienthoai`
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `quanly_cuahang_dienthoai`;

-- 1. Bảng Danh sách sản phẩm
CREATE TABLE IF NOT EXISTS `danh_sach_san_pham` (
    `Mã sản phẩm` VARCHAR(20) NOT NULL,
    `Tên sản phẩm` VARCHAR(150) NOT NULL,
    `Đơn giá` DECIMAL(15, 2) NOT NULL,
    CONSTRAINT `pk_san_pham` PRIMARY KEY (`Mã sản phẩm`),
    CONSTRAINT `chk_sp_dongia` CHECK (`Đơn giá` >= 0),
    INDEX `idx_sp_ten` (`Tên sản phẩm`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Bảng Kho hàng (quan hệ 1-1 với Sản phẩm)
CREATE TABLE IF NOT EXISTS `kho_hang` (
    `Mã sản phẩm` VARCHAR(20) NOT NULL,
    `Tên sản phẩm` VARCHAR(150) NOT NULL,
    `Số lượng` INT NOT NULL DEFAULT 0,
    CONSTRAINT `pk_kho_hang` PRIMARY KEY (`Mã sản phẩm`),
    CONSTRAINT `chk_kho_soluong` CHECK (`Số lượng` >= 0),
    CONSTRAINT `fk_kho_san_pham` FOREIGN KEY (`Mã sản phẩm`)
        REFERENCES `danh_sach_san_pham`(`Mã sản phẩm`)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Bảng Danh sách khách hàng
CREATE TABLE IF NOT EXISTS `danh_sach_khach_hang` (
    `Mã khách hàng` VARCHAR(20) NOT NULL,
    `Tên khách hàng` VARCHAR(100) NOT NULL,
    `Số điện thoại` VARCHAR(15) NOT NULL,
    `Địa chỉ` VARCHAR(255) NOT NULL,
    `Mã đơn mua` VARCHAR(20) NULL,
    CONSTRAINT `pk_khach_hang` PRIMARY KEY (`Mã khách hàng`),
    CONSTRAINT `uq_kh_sdt` UNIQUE (`Số điện thoại`),
    INDEX `idx_kh_ten` (`Tên khách hàng`),
    INDEX `idx_kh_madon` (`Mã đơn mua`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Bảng Đơn khách mua hàng (quan hệ 1-N với Khách hàng và Sản phẩm)
CREATE TABLE IF NOT EXISTS `don_khach_mua_hang` (
    `Mã đơn mua` VARCHAR(20) NOT NULL,
    `Mã khách hàng` VARCHAR(20) NULL,
    `Mã sản phẩm` VARCHAR(20) NOT NULL,
    `Số lượng` INT NOT NULL,
    `Thành tiền` DECIMAL(15, 2) NOT NULL,
    `Ngày mua hàng` DATE NOT NULL,
    CONSTRAINT `pk_don_mua` PRIMARY KEY (`Mã đơn mua`),
    CONSTRAINT `chk_donmua_soluong` CHECK (`Số lượng` > 0),
    CONSTRAINT `chk_donmua_thanhtien` CHECK (`Thành tiền` >= 0),
    CONSTRAINT `fk_donmua_khach_hang` FOREIGN KEY (`Mã khách hàng`)
        REFERENCES `danh_sach_khach_hang`(`Mã khách hàng`)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_donmua_san_pham` FOREIGN KEY (`Mã sản phẩm`)
        REFERENCES `danh_sach_san_pham`(`Mã sản phẩm`)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX `idx_donmua_ngay` (`Ngày mua hàng`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Bảng Đơn nhập hàng (quan hệ 1-N với Sản phẩm)
CREATE TABLE IF NOT EXISTS `don_nhap_hang` (
    `Mã đơn nhập` VARCHAR(20) NOT NULL,
    `Mã sản phẩm` VARCHAR(20) NOT NULL,
    `Số lượng` INT NOT NULL,
    `Thành tiền` DECIMAL(15, 2) NOT NULL,
    `Ngày nhập hàng` DATE NOT NULL,
    CONSTRAINT `pk_don_nhap` PRIMARY KEY (`Mã đơn nhập`),
    CONSTRAINT `chk_donnhap_soluong` CHECK (`Số lượng` > 0),
    CONSTRAINT `chk_donnhap_thanhtien` CHECK (`Thành tiền` >= 0),
    CONSTRAINT `fk_donnhap_san_pham` FOREIGN KEY (`Mã sản phẩm`)
        REFERENCES `danh_sach_san_pham`(`Mã sản phẩm`)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX `idx_donnhap_ngay` (`Ngày nhập hàng`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Dữ liệu mẫu (10 bản ghi/bảng, tiếng Việt có dấu)
-- ============================================================================
INSERT IGNORE INTO `danh_sach_san_pham` (`Mã sản phẩm`, `Tên sản phẩm`, `Đơn giá`) VALUES
('SP01', 'iPhone 15 Pro Max 256GB Titan Tự Nhiên', 29990000),
('SP02', 'iPhone 14 128GB Chính Hãng VN/A', 16490000),
('SP03', 'Samsung Galaxy S24 Ultra 256GB Xám Titan', 27990000),
('SP04', 'Samsung Galaxy A55 5G 128GB Xanh', 9490000),
('SP05', 'Xiaomi 14 5G 256GB Đen', 19990000),
('SP06', 'OPPO Reno11 F 5G 256GB Xanh Dương', 8490000),
('SP07', 'Vivo V30e 5G 256GB Nâu Đỏ', 9290000),
('SP08', 'Realme 12 Pro+ 5G 256GB Vàng Kem', 10990000),
('SP09', 'iPhone 13 128GB Trắng Ngọc Trai', 13790000),
('SP10', 'Samsung Galaxy Z Flip5 256GB Tím Nhạt', 17490000);

INSERT IGNORE INTO `kho_hang` (`Mã sản phẩm`, `Tên sản phẩm`, `Số lượng`) VALUES
('SP01', 'iPhone 15 Pro Max 256GB Titan Tự Nhiên', 18),
('SP02', 'iPhone 14 128GB Chính Hãng VN/A', 25),
('SP03', 'Samsung Galaxy S24 Ultra 256GB Xám Titan', 15),
('SP04', 'Samsung Galaxy A55 5G 128GB Xanh', 30),
('SP05', 'Xiaomi 14 5G 256GB Đen', 12),
('SP06', 'OPPO Reno11 F 5G 256GB Xanh Dương', 22),
('SP07', 'Vivo V30e 5G 256GB Nâu Đỏ', 16),
('SP08', 'Realme 12 Pro+ 5G 256GB Vàng Kem', 14),
('SP09', 'iPhone 13 128GB Trắng Ngọc Trai', 20),
('SP10', 'Samsung Galaxy Z Flip5 256GB Tím Nhạt', 9);

INSERT IGNORE INTO `danh_sach_khach_hang` (`Mã khách hàng`, `Tên khách hàng`, `Số điện thoại`, `Địa chỉ`, `Mã đơn mua`) VALUES
('KH01', 'Nguyễn Văn An', '0912345601', '12 Nguyễn Trãi, Thanh Xuân, Hà Nội', 'DM01'),
('KH02', 'Trần Thị Bình', '0912345602', '45 Cầu Giấy, Cầu Giấy, Hà Nội', 'DM02'),
('KH03', 'Lê Hoàng Cường', '0912345603', '88 Giải Phóng, Hai Bà Trưng, Hà Nội', 'DM03'),
('KH04', 'Phạm Minh Dung', '0912345604', '102 Trần Phú, Hà Đông, Hà Nội', 'DM04'),
('KH05', 'Hoàng Tuấn Em', '0912345605', '27 Lê Lợi, Hải Châu, Đà Nẵng', 'DM05'),
('KH06', 'Vũ Ngọc Hà', '0912345606', '64 Nguyễn Huệ, Quận 1, TP. Hồ Chí Minh', 'DM06'),
('KH07', 'Đặng Quốc Khánh', '0912345607', '19 Quang Trung, Gò Vấp, TP. Hồ Chí Minh', 'DM07'),
('KH08', 'Bùi Thị Lan', '0912345608', '53 Lạch Tray, Ngô Quyền, Hải Phòng', 'DM08'),
('KH09', 'Đỗ Đức Mạnh', '0912345609', '71 Hùng Vương, TP. Huế', 'DM09'),
('KH10', 'Ngô Thanh Phương', '0912345610', '35 Cách Mạng Tháng Tám, Ninh Kiều, Cần Thơ', 'DM10');

INSERT IGNORE INTO `don_khach_mua_hang` (`Mã đơn mua`, `Mã khách hàng`, `Mã sản phẩm`, `Số lượng`, `Thành tiền`, `Ngày mua hàng`) VALUES
('DM01', 'KH01', 'SP01', 1, 29990000, '2026-10-01'),
('DM02', 'KH02', 'SP02', 2, 32980000, '2026-10-02'),
('DM03', 'KH03', 'SP03', 1, 27990000, '2026-10-03'),
('DM04', 'KH04', 'SP04', 1, 9490000, '2026-10-05'),
('DM05', 'KH05', 'SP05', 1, 19990000, '2026-10-06'),
('DM06', 'KH06', 'SP06', 2, 16980000, '2026-10-08'),
('DM07', 'KH07', 'SP07', 1, 9290000, '2026-10-10'),
('DM08', 'KH08', 'SP08', 1, 10990000, '2026-10-12'),
('DM09', 'KH09', 'SP09', 1, 13790000, '2026-10-14'),
('DM10', 'KH10', 'SP10', 1, 17490000, '2026-10-15');

INSERT IGNORE INTO `don_nhap_hang` (`Mã đơn nhập`, `Mã sản phẩm`, `Số lượng`, `Thành tiền`, `Ngày nhập hàng`) VALUES
('DN01', 'SP01', 20, 520000000, '2026-09-15'),
('DN02', 'SP02', 25, 350000000, '2026-09-16'),
('DN03', 'SP03', 15, 360000000, '2026-09-18'),
('DN04', 'SP04', 30, 240000000, '2026-09-20'),
('DN05', 'SP05', 15, 255000000, '2026-09-21'),
('DN06', 'SP06', 25, 175000000, '2026-09-22'),
('DN07', 'SP07', 18, 135000000, '2026-09-24'),
('DN08', 'SP08', 15, 138000000, '2026-09-25'),
('DN09', 'SP09', 22, 264000000, '2026-09-26'),
('DN10', 'SP10', 10, 145000000, '2026-09-28');
