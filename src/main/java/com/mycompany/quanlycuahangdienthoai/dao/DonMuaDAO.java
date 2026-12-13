package com.mycompany.quanlycuahangdienthoai.dao;

import com.mycompany.quanlycuahangdienthoai.model.DonMua;
import com.mycompany.quanlycuahangdienthoai.util.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO thao tác bảng {@code don_khach_mua_hang}.
 */
public class DonMuaDAO implements GenericDAO<DonMua, String> {

    private static final String SELECT_COLS =
            "`Mã đơn mua`, `Mã khách hàng`, `Mã sản phẩm`, `Số lượng`, `Thành tiền`, `Ngày mua hàng`";

    @Override
    public List<DonMua> findAll() throws SQLException {
        String sql = "SELECT " + SELECT_COLS + " FROM `don_khach_mua_hang` ORDER BY `Ngày mua hàng` DESC, `Mã đơn mua`";
        List<DonMua> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public Optional<DonMua> findById(String maDonMua) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            return findById(con, maDonMua);
        }
    }

    public Optional<DonMua> findById(Connection con, String maDonMua) throws SQLException {
        String sql = "SELECT " + SELECT_COLS + " FROM `don_khach_mua_hang` WHERE `Mã đơn mua` = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maDonMua);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<DonMua> search(String keyword) throws SQLException {
        String sql = "SELECT " + SELECT_COLS + " FROM `don_khach_mua_hang` "
                + "WHERE `Mã đơn mua` LIKE ? OR IFNULL(`Mã khách hàng`, '') LIKE ? OR `Mã sản phẩm` LIKE ? "
                + "ORDER BY `Ngày mua hàng` DESC, `Mã đơn mua`";
        List<DonMua> list = new ArrayList<>();
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public boolean insert(DonMua dm) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            return insert(con, dm);
        }
    }

    public boolean insert(Connection con, DonMua dm) throws SQLException {
        String sql = "INSERT INTO `don_khach_mua_hang` "
                + "(`Mã đơn mua`, `Mã khách hàng`, `Mã sản phẩm`, `Số lượng`, `Thành tiền`, `Ngày mua hàng`) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dm.getMaDonMua());
            if (dm.getMaKhachHang() == null || dm.getMaKhachHang().isBlank()) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, dm.getMaKhachHang().trim());
            }
            ps.setString(3, dm.getMaSanPham());
            ps.setInt(4, dm.getSoLuong());
            ps.setBigDecimal(5, dm.getThanhTien());
            ps.setDate(6, Date.valueOf(dm.getNgayMuaHang()));
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(DonMua dm) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            return update(con, dm);
        }
    }

    public boolean update(Connection con, DonMua dm) throws SQLException {
        String sql = "UPDATE `don_khach_mua_hang` "
                + "SET `Mã khách hàng` = ?, `Mã sản phẩm` = ?, `Số lượng` = ?, `Thành tiền` = ?, `Ngày mua hàng` = ? "
                + "WHERE `Mã đơn mua` = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (dm.getMaKhachHang() == null || dm.getMaKhachHang().isBlank()) {
                ps.setNull(1, Types.VARCHAR);
            } else {
                ps.setString(1, dm.getMaKhachHang().trim());
            }
            ps.setString(2, dm.getMaSanPham());
            ps.setInt(3, dm.getSoLuong());
            ps.setBigDecimal(4, dm.getThanhTien());
            ps.setDate(5, Date.valueOf(dm.getNgayMuaHang()));
            ps.setString(6, dm.getMaDonMua());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(String maDonMua) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            return delete(con, maDonMua);
        }
    }

    public boolean delete(Connection con, String maDonMua) throws SQLException {
        String sql = "DELETE FROM `don_khach_mua_hang` WHERE `Mã đơn mua` = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maDonMua);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Truy vấn thống kê tổng số đơn và tổng doanh thu bán hàng (N3).
     */
    public BigDecimal getTongDoanhThu() throws SQLException {
        String sql = "SELECT COALESCE(SUM(`Thành tiền`), 0) FROM `don_khach_mua_hang`";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    private DonMua mapRow(ResultSet rs) throws SQLException {
        Date sqlDate = rs.getDate("Ngày mua hàng");
        return new DonMua(
                rs.getString("Mã đơn mua"),
                rs.getString("Mã khách hàng"),
                rs.getString("Mã sản phẩm"),
                rs.getInt("Số lượng"),
                rs.getBigDecimal("Thành tiền"),
                sqlDate == null ? null : sqlDate.toLocalDate()
        );
    }
}
