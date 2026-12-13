package com.mycompany.quanlycuahangdienthoai.service;

import com.mycompany.quanlycuahangdienthoai.dao.DonMuaDAO;
import com.mycompany.quanlycuahangdienthoai.dao.KhachHangDAO;
import com.mycompany.quanlycuahangdienthoai.dao.KhoHangDAO;
import com.mycompany.quanlycuahangdienthoai.dao.SanPhamDAO;
import com.mycompany.quanlycuahangdienthoai.model.DonMua;
import com.mycompany.quanlycuahangdienthoai.model.KhoHang;
import com.mycompany.quanlycuahangdienthoai.model.SanPham;
import com.mycompany.quanlycuahangdienthoai.util.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Lớp nghiệp vụ xử lý Đơn khách mua hàng kèm giao dịch cập nhật Kho hàng và Khách hàng.
 */
public class DonMuaService {

    private final DonMuaDAO donMuaDAO = new DonMuaDAO();
    private final SanPhamDAO sanPhamDAO = new SanPhamDAO();
    private final KhoHangDAO khoHangDAO = new KhoHangDAO();
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();

    public List<DonMua> layTatCa() throws SQLException {
        return donMuaDAO.findAll();
    }

    public List<DonMua> timKiem(String tuKhoa) throws SQLException {
        return donMuaDAO.search(tuKhoa);
    }

    public BigDecimal tinhThanhTien(String maSanPham, int soLuong) throws SQLException {
        SanPham sp = sanPhamDAO.findById(maSanPham)
                .orElseThrow(() -> new IllegalArgumentException("Mã sản phẩm '" + maSanPham + "' không tồn tại."));
        return sp.getDonGia().multiply(BigDecimal.valueOf(soLuong));
    }

    /**
     * Tạo đơn mua mới: kiểm tra tồn kho -> thêm đơn -> trừ tồn kho -> cập nhật mã đơn mới nhất cho khách.
     */
    public void taoDonMua(DonMua dm) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                if (donMuaDAO.findById(con, dm.getMaDonMua()).isPresent()) {
                    throw new IllegalArgumentException("Mã đơn mua '" + dm.getMaDonMua() + "' đã tồn tại.");
                }
                sanPhamDAO.findById(con, dm.getMaSanPham())
                        .orElseThrow(() -> new IllegalArgumentException("Mã sản phẩm '" + dm.getMaSanPham() + "' không tồn tại."));

                KhoHang kho = khoHangDAO.findById(con, dm.getMaSanPham())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Sản phẩm '" + dm.getMaSanPham() + "' chưa có trong kho hàng."));
                if (kho.getSoLuong() < dm.getSoLuong()) {
                    throw new IllegalArgumentException(
                            "Số lượng tồn kho không đủ! Tồn hiện tại của '" + dm.getMaSanPham()
                            + "' chỉ còn " + kho.getSoLuong() + ".");
                }

                donMuaDAO.insert(con, dm);
                khoHangDAO.adjustStock(con, dm.getMaSanPham(), -dm.getSoLuong());

                if (dm.getMaKhachHang() != null && !dm.getMaKhachHang().isBlank()) {
                    khachHangDAO.updateLatestOrder(con, dm.getMaKhachHang(), dm.getMaDonMua());
                }
                con.commit();
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    /**
     * Cập nhật đơn mua: hoàn tồn kho của đơn cũ, kiểm tra và trừ tồn kho theo đơn mới.
     */
    public void suaDonMua(DonMua dmMoi) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                DonMua dmCu = donMuaDAO.findById(con, dmMoi.getMaDonMua())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Không tìm thấy đơn mua có mã '" + dmMoi.getMaDonMua() + "'."));
                sanPhamDAO.findById(con, dmMoi.getMaSanPham())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Mã sản phẩm '" + dmMoi.getMaSanPham() + "' không tồn tại."));

                // Hoàn trả tồn kho cũ trước khi kiểm tra tồn kho mới
                khoHangDAO.adjustStock(con, dmCu.getMaSanPham(), dmCu.getSoLuong());

                KhoHang khoMoi = khoHangDAO.findById(con, dmMoi.getMaSanPham())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Sản phẩm '" + dmMoi.getMaSanPham() + "' chưa có trong kho hàng."));
                if (khoMoi.getSoLuong() < dmMoi.getSoLuong()) {
                    throw new IllegalArgumentException(
                            "Số lượng tồn kho không đủ để cập nhật! Tồn khả dụng: " + khoMoi.getSoLuong() + ".");
                }

                khoHangDAO.adjustStock(con, dmMoi.getMaSanPham(), -dmMoi.getSoLuong());
                donMuaDAO.update(con, dmMoi);

                if (dmMoi.getMaKhachHang() != null && !dmMoi.getMaKhachHang().isBlank()) {
                    khachHangDAO.updateLatestOrder(con, dmMoi.getMaKhachHang(), dmMoi.getMaDonMua());
                }
                con.commit();
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    /**
     * Xóa đơn mua và hoàn trả số lượng sản phẩm vào kho hàng trong cùng giao dịch.
     */
    public void xoaDonMua(String maDonMua) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                DonMua dmCu = donMuaDAO.findById(con, maDonMua)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Không tìm thấy đơn mua có mã '" + maDonMua + "' để xóa."));
                donMuaDAO.delete(con, maDonMua);
                khoHangDAO.adjustStock(con, dmCu.getMaSanPham(), dmCu.getSoLuong());
                con.commit();
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            }
        }
    }
}
